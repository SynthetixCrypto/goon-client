package org.goonclient.goondebug;

import org.goonclient.goondebug.pack.GoonClientSettings;
import org.goonclient.goondebug.prism.PrismInstallation;
import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Preflight {

    public static final String PRISM_DOWNLOAD = "https://prismlauncher.org/download/";

    private static final long REQUIRED_BYTES = 3L * 1024 * 1024 * 1024;

    public static final class NotReady extends IOException {
        public NotReady(String message) {
            super(message);
        }
    }

    public enum Level {
        OK,
        WARN,
        BLOCKED
    }

    public record Check(Level level, String label, String detail, String fix) {

        public boolean blocking() {
            return level == Level.BLOCKED;
        }
    }

    public static List<Check> inspect(Config config) {
        List<Check> checks = new ArrayList<>();
        checks.add(javaCheck());
        checks.add(prismCheck(config));
        checks.add(diskCheck(config));
        checks.add(settingsCheck(config));
        checks.add(worldCheck(config));
        checks.add(reportDirCheck(config));
        return checks;
    }

    public static boolean blocked(List<Check> checks) {
        return checks.stream().anyMatch(Check::blocking);
    }

    public static void requireOk(Config config) throws IOException {
        Log.section("Checking your setup");
        List<Check> checks = inspect(config);
        for (Check check : checks) {
            String mark = switch (check.level()) {
                case OK -> "  ok   ";
                case WARN -> "  note ";
                case BLOCKED -> "  STOP ";
            };
            Log.raw(mark + check.label() + (check.detail().isBlank() ? "" : "  -  " + check.detail()));
        }

        List<Check> blockers = checks.stream().filter(Check::blocking).toList();
        if (blockers.isEmpty()) {
            return;
        }

        StringBuilder message = new StringBuilder("Cannot start yet:\n");
        for (Check blocker : blockers) {
            message.append("\n  ").append(blocker.label());
            if (!blocker.detail().isBlank()) {
                message.append("\n  ").append(blocker.detail());
            }
            if (!blocker.fix().isBlank()) {
                message.append("\n  -> ").append(blocker.fix().replace("\n", "\n     "));
            }
            message.append('\n');
        }
        throw new NotReady(message.toString());
    }


    private static Check javaCheck() {
        return new Check(Level.OK, "Java " + System.getProperty("java.specification.version"),
                System.getProperty("java.home", ""), "");
    }

    private static Check prismCheck(Config config) {
        Path dataDir = config.prismDir != null ? config.prismDir : PrismInstallation.findDataDir();
        Path exe = config.prismExe != null
                ? PrismInstallation.resolveExecutable(config.prismExe)
                : PrismInstallation.findExecutable();

        if (dataDir == null && exe == null) {
            return new Check(Level.BLOCKED, "Prism Launcher not found", "",
                    "Install Prism Launcher from " + PRISM_DOWNLOAD + " and start it once,\n"
                            + "or pass --prism-dir and --prism-exe if you keep it somewhere unusual.");
        }
        if (dataDir == null || !Files.isDirectory(dataDir)) {
            return new Check(Level.BLOCKED, "Prism Launcher's data folder is missing",
                    dataDir == null ? "" : dataDir.toString(),
                    "Start Prism Launcher once so it creates its folder, or pass --prism-dir <path>.");
        }
        if (exe == null) {
            return new Check(Level.BLOCKED, "Prism Launcher's program file was not found",
                    "its data folder is at " + dataDir,
                    "Pass --prism-exe <path> pointing at the Prism Launcher program.");
        }
        if (Files.isDirectory(exe)) {
            return new Check(Level.BLOCKED, "That is a folder, not the Prism Launcher program",
                    exe.toString(),
                    "Pick the program file itself (" + PrismInstallation.binaryName()
                            + ") inside that folder.");
        }
        if (!PrismInstallation.isProgram(exe)) {
            return new Check(Level.BLOCKED, "Prism Launcher cannot be run", exe.toString(),
                    "Check that " + exe + " exists and is executable.");
        }
        return new Check(Level.OK, "Prism Launcher", dataDir + "  (" + exe + ")", "");
    }

    private static Check diskCheck(Config config) {
        Path dataDir = config.prismDir != null ? config.prismDir : PrismInstallation.findDataDir();
        Path probe = existingAncestor(dataDir != null ? dataDir : config.reportDir.toAbsolutePath());
        if (probe == null) {
            return new Check(Level.WARN, "Free disk space could not be checked", "", "");
        }
        try {
            FileStore store = Files.getFileStore(probe);
            long free = store.getUsableSpace();
            String human = String.format(Locale.ROOT, "%.1f GB free", free / 1024.0 / 1024 / 1024);
            if (free < REQUIRED_BYTES) {
                return new Check(Level.BLOCKED, "Not enough disk space", human + " on " + probe,
                        "The modpack, Minecraft and a benchmark world need about 3 GB.\n"
                                + "Free some space and try again.");
            }
            return new Check(Level.OK, "Disk space", human, "");
        } catch (IOException e) {
            return new Check(Level.WARN, "Free disk space could not be checked", e.getMessage(), "");
        }
    }

    private static Check worldCheck(Config config) {
        if (config.dryRun) {
            return new Check(Level.OK, "Benchmark world", "not needed for a dry run", "");
        }
        if (config.serverAddress != null && !config.serverAddress.isBlank()) {
            return new Check(Level.OK, "Measuring on a server", config.serverAddress, "");
        }
        if (config.copyWorldFrom != null) {
            if (!Files.isRegularFile(config.copyWorldFrom.resolve("level.dat"))) {
                return new Check(Level.BLOCKED, "That is not a Minecraft world",
                        config.copyWorldFrom + " has no level.dat",
                        "Point --copy-world at a world folder, the one containing level.dat.");
            }
            return new Check(Level.OK, "Measuring in a copy of your world",
                    config.copyWorldFrom.toString(), "");
        }
        if (worldAlreadyPresent(config)) {
            return new Check(Level.OK, "Benchmark world",
                    "'" + config.worldName + "' is already there", "");
        }
        return new Check(Level.OK, "Benchmark world",
                "the game will make '" + config.worldName + "' on its first launch", "");
    }

    private static Check settingsCheck(Config config) {
        if (!config.copySettings) {
            return new Check(Level.OK, "Your GoonClient settings",
                    "not being copied (--no-goonclient-settings)", "");
        }
        Path launcherDir = GoonClientSettings.findDataDir(config.goonClientDir);
        if (launcherDir == null) {
            return new Check(Level.WARN, "GoonClient was not found",
                    "measuring with default settings instead of yours",
                    "Pass --goonclient-dir <path> if you keep GoonClient somewhere unusual.");
        }
        return new Check(Level.OK, "Your GoonClient settings", launcherDir.toString(), "");
    }

    private static boolean worldAlreadyPresent(Config config) {
        Path dataDir = config.prismDir != null ? config.prismDir : PrismInstallation.findDataDir();
        if (dataDir == null) {
            return false;
        }
        Path instance = dataDir.resolve("instances").resolve(config.instanceId);
        for (String gameDir : new String[] {".minecraft", "minecraft"}) {
            Path world = instance.resolve(gameDir).resolve("saves").resolve(config.worldName);
            if (Files.isRegularFile(world.resolve("level.dat"))) {
                return true;
            }
        }
        return false;
    }

    private static Check reportDirCheck(Config config) {
        Path dir = config.reportDir.toAbsolutePath();
        Path existing = existingAncestor(dir);
        if (existing == null || !Files.isWritable(existing)) {
            return new Check(Level.BLOCKED, "Reports cannot be written", dir.toString(),
                    "Pass --report-dir <path> pointing somewhere writable.");
        }
        return new Check(Level.OK, "Reports will be written to", dir.toString(), "");
    }

    private static Path existingAncestor(Path path) {
        for (Path current = path; current != null; current = current.getParent()) {
            if (Files.exists(current)) {
                return current;
            }
        }
        return null;
    }
}
