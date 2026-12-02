package org.goonclient.goondebug.prism;

import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PrismInstallation {

    private final Path dataDir;
    private final Path executable;

    private PrismInstallation(Path dataDir, Path executable) {
        this.dataDir = dataDir;
        this.executable = executable;
    }

    public Path dataDir() {
        return dataDir;
    }

    public Path instancesDir() {
        return dataDir.resolve("instances");
    }

    public Path executable() {
        return executable;
    }

    public static PrismInstallation locate(Path dataDirOverride, Path executableOverride) throws IOException {
        Path dataDir = dataDirOverride != null ? dataDirOverride : findDataDir();
        if (dataDir == null) {
            throw new IOException("""
                    Could not find Prism Launcher's data directory.
                    Install Prism Launcher and run it once, or pass --prism-dir <path>.""");
        }
        if (!Files.isDirectory(dataDir)) {
            throw new IOException("Prism data directory does not exist: " + dataDir);
        }

        Path executable = executableOverride != null
                ? resolveExecutable(executableOverride)
                : findExecutable();
        if (executable == null) {
            throw new IOException("""
                    Found Prism's data directory but not its executable.
                    Pass --prism-exe <path> to point at it.""");
        }
        if (!isProgram(executable)) {
            throw new IOException("""
                    That is not the Prism Launcher program: %s
                    Point at the program file itself (%s), not the folder it lives in."""
                    .formatted(executable, binaryName()));
        }

        Files.createDirectories(dataDir.resolve("instances"));
        Log.info("Prism data directory: " + dataDir);
        Log.info("Prism executable: " + executable);
        return new PrismInstallation(dataDir, executable);
    }

    public static Path findDataDir() {
        for (Path candidate : dataDirCandidates()) {
            if (candidate != null && Files.isDirectory(candidate)) {
                return candidate;
            }
        }
        Path executable = findExecutable();
        if (executable != null && executable.getParent() != null
                && Files.isDirectory(executable.getParent().resolve("instances"))) {
            return executable.getParent();
        }
        return null;
    }

    private static List<Path> dataDirCandidates() {
        List<Path> out = new ArrayList<>();
        String home = System.getProperty("user.home", "");
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);

        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            if (appData != null) {
                out.add(Paths.get(appData, "PrismLauncher"));
            }
            out.add(Paths.get(home, "AppData", "Roaming", "PrismLauncher"));
        } else if (os.contains("mac")) {
            out.add(Paths.get(home, "Library", "Application Support", "PrismLauncher"));
        } else {
            String xdg = System.getenv("XDG_DATA_HOME");
            if (xdg != null && !xdg.isBlank()) {
                out.add(Paths.get(xdg, "PrismLauncher"));
            }
            out.add(Paths.get(home, ".local", "share", "PrismLauncher"));
            out.add(Paths.get(home, ".var", "app", "org.prismlauncher.PrismLauncher", "data", "PrismLauncher"));
        }
        return out;
    }

    public static String binaryName() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")
                ? "prismlauncher.exe"
                : "prismlauncher";
    }

    public static boolean isProgram(Path path) {
        return path != null && Files.isRegularFile(path) && Files.isExecutable(path);
    }

    public static Path resolveExecutable(Path chosen) {
        if (chosen == null || isProgram(chosen)) {
            return chosen;
        }
        if (Files.isDirectory(chosen)) {
            for (Path candidate : List.of(
                    chosen.resolve(binaryName()),
                    chosen.resolve("bin").resolve(binaryName()),
                    chosen.resolve("Contents").resolve("MacOS").resolve("prismlauncher"))) {
                if (isProgram(candidate)) {
                    return candidate;
                }
            }
        }
        return chosen;
    }

    public static Path findExecutable() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String binary = binaryName();

        String path = System.getenv("PATH");
        if (path != null) {
            for (String dir : path.split(java.io.File.pathSeparator)) {
                if (dir.isBlank()) {
                    continue;
                }
                Path candidate = Paths.get(dir, binary);
                if (isProgram(candidate)) {
                    return candidate;
                }
            }
        }

        String home = System.getProperty("user.home", "");
        List<Path> extra = new ArrayList<>();
        if (os.contains("win")) {
            String localAppData = System.getenv("LOCALAPPDATA");
            for (String folder : new String[] {"Prism Launcher", "PrismLauncher"}) {
                extra.add(Paths.get("C:", "Program Files", folder, binary));
                extra.add(Paths.get("C:", "Program Files (x86)", folder, binary));
                if (localAppData != null) {
                    extra.add(Paths.get(localAppData, "Programs", folder, binary));
                }
                extra.add(Paths.get(home, "AppData", "Local", "Programs", folder, binary));
            }
        } else if (os.contains("mac")) {
            extra.add(Paths.get("/Applications/Prism Launcher.app/Contents/MacOS/prismlauncher"));
        } else {
            extra.add(Paths.get("/usr/bin/prismlauncher"));
            extra.add(Paths.get("/var/lib/flatpak/exports/bin/org.prismlauncher.PrismLauncher"));
            extra.add(Paths.get(home, ".local", "share", "flatpak", "exports", "bin",
                    "org.prismlauncher.PrismLauncher"));
        }
        for (Path candidate : extra) {
            if (isProgram(candidate)) {
                return candidate;
            }
        }
        return null;
    }
}
