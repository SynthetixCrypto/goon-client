package org.goonclient.goondebug;

import org.goonclient.goondebug.pack.GoonClientCatalog;
import org.goonclient.goondebug.pack.PackInstaller;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Config {

    public static final String VERSION = readVersion();

    private static String readVersion() {
        String packaged = Config.class.getPackage() == null
                ? null
                : Config.class.getPackage().getImplementationVersion();
        return packaged == null || packaged.isBlank() ? "1.0.2" : packaged;
    }

    public static final class BadOption extends RuntimeException {
        public BadOption(String message) {
            super(message);
        }
    }

    public static final String PERFORMANCE_BUNDLE = "performance";

    public String baseUrl = GoonClientCatalog.DEFAULT_BASE_URL;
    public String minecraftVersion;
    public String loader = "fabric";
    public List<String> bundles = new ArrayList<>(List.of("performance", "qol", "hud", "utility"));
    public List<String> exclusions = new ArrayList<>(PackInstaller.DEFAULT_EXCLUSIONS);

    public String instanceId = "GoonDebug";
    public String playerName = "GoonDebug";

    public String worldName = "goondebug";
    public long worldSeed = 3000L;
    public Path copyWorldFrom;
    public String serverAddress;

    public Path goonClientDir;
    public boolean copySettings = true;

    public int warmupSeconds = 75;
    public int measureSeconds = 90;
    public int worldTimeoutSeconds = 300;
    public int calibrationRuns = 3;
    public int maxRepeats = 3;

    public double thresholdFraction = 0.5;
    public double noiseMultiplier = 2.0;
    public double minimumDeadBandFps = 2.0;
    public double minimumGapFps = 5.0;
    public double minimumGapFraction = 0.05;

    public int memoryMegabytes = 4096;
    public int windowWidth = 1280;
    public int windowHeight = 720;
    public int renderDistance = 12;
    public int simulationDistance = 12;

    public Path prismDir;
    public Path prismExe;
    public String javaPath;

    public boolean findAll;
    public boolean setupOnly;
    public boolean dryRun;
    public boolean help;
    public boolean version;

    public boolean gui;
    public boolean noGui;

    public boolean checkForUpdates = true;

    public Path reportDir = Paths.get("goondebug-reports");

    private boolean reportDirChosen;

    private static final List<String> KNOWN = List.of(
            "--help", "--version", "--verbose", "--gui", "--no-gui", "--no-update-check",
            "--find-all", "--setup-only", "--dry-run",
            "--base-url", "--minecraft", "--loader", "--bundles",
            "--exclude", "--instance", "--player", "--world", "--seed", "--copy-world", "--server",
            "--goonclient-dir", "--no-goonclient-settings",
            "--warmup", "--measure", "--world-timeout", "--calibration-runs", "--repeats",
            "--threshold", "--noise-multiplier", "--memory", "--render-distance",
            "--resolution", "--prism-dir", "--prism-exe", "--java", "--report-dir");

    public static Config parse(String[] args) {
        Config config = new Config();
        List<String> tokens = expand(args);

        for (int i = 0; i < tokens.size(); i++) {
            String arg = tokens.get(i);
            switch (arg) {
                case "-h", "--help" -> config.help = true;
                case "-V", "--version" -> config.version = true;
                case "--gui" -> config.gui = true;
                case "--no-gui", "--cli", "--console" -> config.noGui = true;
                case "--no-update-check" -> config.checkForUpdates = false;
                case "--find-all" -> config.findAll = true;
                case "--setup-only" -> config.setupOnly = true;
                case "--dry-run" -> config.dryRun = true;
                case "--base-url" -> config.baseUrl = value(tokens, ++i, arg, "<url>");
                case "--minecraft" -> config.minecraftVersion = value(tokens, ++i, arg, "1.21.4");
                case "--loader" -> config.loader = value(tokens, ++i, arg, "fabric");
                case "--bundles" -> config.bundles = csv(value(tokens, ++i, arg, "performance,qol"));
                case "--exclude" -> config.exclusions.addAll(csv(value(tokens, ++i, arg, "somemod")));
                case "--instance" -> config.instanceId = value(tokens, ++i, arg, "GoonDebug");
                case "--player" -> config.playerName = value(tokens, ++i, arg, "GoonDebug");
                case "--world" -> config.worldName = value(tokens, ++i, arg, "<name>");
                case "--seed" -> config.worldSeed = seed(tokens, ++i, arg);
                case "--goonclient-dir" -> config.goonClientDir = Paths.get(value(tokens, ++i, arg, "<path>"));
                case "--no-goonclient-settings" -> config.copySettings = false;
                case "--copy-world" -> config.copyWorldFrom = Paths.get(value(tokens, ++i, arg, "<path>"));
                case "--server" -> config.serverAddress = value(tokens, ++i, arg, "play.example.com");
                case "--warmup" -> config.warmupSeconds = integer(tokens, ++i, arg, "75");
                case "--measure" -> config.measureSeconds = integer(tokens, ++i, arg, "90");
                case "--world-timeout" -> config.worldTimeoutSeconds = integer(tokens, ++i, arg, "300");
                case "--calibration-runs" -> config.calibrationRuns = integer(tokens, ++i, arg, "3");
                case "--repeats" -> config.maxRepeats = integer(tokens, ++i, arg, "3");
                case "--threshold" -> config.thresholdFraction = decimal(tokens, ++i, arg, "0.5");
                case "--noise-multiplier" -> config.noiseMultiplier = decimal(tokens, ++i, arg, "2.0");
                case "--memory" -> config.memoryMegabytes = integer(tokens, ++i, arg, "4096");
                case "--render-distance" -> {
                    config.renderDistance = integer(tokens, ++i, arg, "12");
                    config.simulationDistance = config.renderDistance;
                }
                case "--resolution" -> {
                    String raw = value(tokens, ++i, arg, "1280x720");
                    String[] parts = raw.toLowerCase(Locale.ROOT).split("x");
                    if (parts.length != 2) {
                        throw new BadOption(arg + " expects a size like 1280x720, but got '" + raw + "'");
                    }
                    config.windowWidth = size(parts[0], arg, raw);
                    config.windowHeight = size(parts[1], arg, raw);
                }
                case "--prism-dir" -> config.prismDir = Paths.get(value(tokens, ++i, arg, "<path>"));
                case "--prism-exe" -> config.prismExe = Paths.get(value(tokens, ++i, arg, "<path>"));
                case "--java" -> config.javaPath = value(tokens, ++i, arg, "<path>");
                case "--report-dir" -> {
                    config.reportDir = Paths.get(value(tokens, ++i, arg, "<path>"));
                    config.reportDirChosen = true;
                }
                default -> throw new BadOption(unknown(arg));
            }
        }

        if (!config.help && !config.version) {
            config.validate();
        }
        return config;
    }

    private static List<String> expand(String[] args) {
        List<String> out = new ArrayList<>(args.length);
        for (String arg : args) {
            int equals = arg.indexOf('=');
            if (arg.startsWith("--") && equals > 2) {
                out.add(arg.substring(0, equals));
                out.add(arg.substring(equals + 1));
            } else {
                out.add(arg);
            }
        }
        return out;
    }

    private void validate() {
        if (thresholdFraction <= 0 || thresholdFraction > 1) {
            throw new BadOption("--threshold is a fraction between 0 and 1, but got " + thresholdFraction);
        }
        if (measureSeconds < 10) {
            throw new BadOption("--measure needs at least 10 seconds; anything shorter cannot "
                    + "describe a frame rate. This pack needs the default of 90.");
        }
        if (warmupSeconds < 0) {
            throw new BadOption("--warmup cannot be negative");
        }
        if (calibrationRuns < 1) {
            throw new BadOption("--calibration-runs needs to be at least 1");
        }
        if (maxRepeats < 1) {
            throw new BadOption("--repeats needs to be at least 1");
        }
        if (memoryMegabytes < 1024) {
            throw new BadOption("--memory needs at least 1024 MB; Minecraft with this pack will "
                    + "not start on less");
        }
        if (renderDistance < 2 || renderDistance > 32) {
            throw new BadOption("--render-distance is between 2 and 32, but got " + renderDistance);
        }
        if (windowWidth < 320 || windowHeight < 240) {
            throw new BadOption("--resolution is at least 320x240, but got "
                    + windowWidth + "x" + windowHeight);
        }
        if (serverAddress != null && copyWorldFrom != null) {
            throw new BadOption("--server and --copy-world measure in different places; pick one");
        }
        if (bundles.isEmpty()) {
            throw new BadOption("--bundles cannot be empty; there would be no mods to search");
        }
        if (!bundles.contains(PERFORMANCE_BUNDLE)) {
            bundles.add(0, PERFORMANCE_BUNDLE);
        }
        if (bundles.size() == 1) {
            throw new BadOption("--bundles only lists the performance bundle, which is never"
                    + " searched; there would be no mods left to test");
        }
    }

    public List<String> searchedBundles() {
        List<String> out = new ArrayList<>(bundles);
        out.remove(PERFORMANCE_BUNDLE);
        return out;
    }


    private static String value(List<String> tokens, int index, String option, String example) {
        if (index >= tokens.size()) {
            throw new BadOption(option + " needs a value, as in: " + option + " " + example);
        }
        String raw = tokens.get(index);
        if (raw.startsWith("--") && KNOWN.contains(raw)) {
            throw new BadOption(option + " needs a value, but the next thing on the line was "
                    + raw + ". Try: " + option + " " + example);
        }
        return raw;
    }

    private static int integer(List<String> tokens, int index, String option, String example) {
        String raw = value(tokens, index, option, example);
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new BadOption(option + " expects a whole number, but got '" + raw
                    + "'. Try: " + option + " " + example);
        }
    }

    private static double decimal(List<String> tokens, int index, String option, String example) {
        String raw = value(tokens, index, option, example);
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            throw new BadOption(option + " expects a number, but got '" + raw
                    + "'. Try: " + option + " " + example);
        }
    }

    private static long seed(List<String> tokens, int index, String option) {
        String raw = value(tokens, index, option, "3000");
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            return raw.hashCode();
        }
    }

    private static int size(String raw, String option, String whole) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new BadOption(option + " expects a size like 1280x720, but got '" + whole + "'");
        }
    }

    private static List<String> csv(String value) {
        List<String> out = new ArrayList<>();
        for (String part : value.split(",")) {
            String trimmed = part.trim().toLowerCase(Locale.ROOT);
            if (!trimmed.isEmpty()) {
                out.add(trimmed);
            }
        }
        return out;
    }

    private static String unknown(String arg) {
        String best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (String candidate : KNOWN) {
            int distance = editDistance(arg, candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        String message = "unknown option " + arg;
        if (best != null && bestDistance <= Math.max(2, arg.length() / 3)) {
            message += ". Did you mean " + best + "?";
        }
        return message;
    }

    private static int editDistance(String a, String b) {
        int[] previous = new int[b.length() + 1];
        int[] current = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) {
            previous[j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            current[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int substitute = previous[j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1);
                current[j] = Math.min(substitute, Math.min(previous[j] + 1, current[j - 1] + 1));
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[b.length()];
    }

    public void useHomeForReports() {
        if (!reportDirChosen) {
            reportDir = Paths.get(System.getProperty("user.home", "."), "GoonDebug");
        }
    }

    public int secondsPerRun() {
        return warmupSeconds + measureSeconds + 90;
    }

    public int estimatedRuns(int candidateCount) {
        int perRound = (int) Math.ceil(Math.log(Math.max(2, candidateCount)) / Math.log(2)) + 1;
        return calibrationRuns * 3 + perRound;
    }

    public static String usage() {
        return """
                GoonDebug - finds the mod that is costing you frames.

                It installs the GoonClient modpack into its own Prism Launcher instance,
                copies your own GoonClient settings into it, measures your frame rate in a
                fixed world, and then halves the mod list until it can name the mod
                responsible. Leave it running and come back.

                USAGE
                  java -jar GoonDebug.jar            open the window and click Start
                  java -jar GoonDebug.jar [options]  run it from the terminal instead

                COMMON
                  --world <name>         Measure in this world instead of making one.
                  --copy-world <path>    Copy one of your own worlds in and measure there.
                  --server <address>     Measure on a server instead of in a world.
                  --seed <n>             Seed for the world it makes. Default: 3000
                  --find-all             Keep going after the first culprit is found.
                  --setup-only           Install everything, then stop before measuring.
                  --dry-run              Install, work out the plan and print it, but never
                                         launch the game. Use this to see what will be tested.
                  --gui / --no-gui       Force the window on or off. Without either, the
                                         window opens when you start it with no options.
                  -V, --version          Print the version and exit.
                  --no-update-check      Do not ask GitHub whether a newer release exists.

                YOUR SETTINGS
                  --goonclient-dir <path> Where GoonClient keeps its data, if not the usual place.
                  --no-goonclient-settings
                                         Measure with default settings instead of yours.

                PACK
                  --minecraft <version>  Default: the newest GoonClient supports.
                  --bundles <a,b,c>      Default: performance,qol,hud,utility
                                         The performance bundle is always installed: it is
                                         the baseline every run is compared against, and it
                                         is never searched. Neither are the mods the pack
                                         marks hidden, which are libraries nobody chose.
                  --exclude <a,b>        Extra mods to leave out. Dynamic FPS always is.

                MEASUREMENT
                  --measure <seconds>    Length of each measurement. Default: 90
                  --warmup <seconds>     Discarded before measuring. Default: 75
                                         GoonDebug rejects anything shorter: this modpack
                                         needs ~75s just to reach a steady frame rate, and
                                         a short window silently measures the warm-up ramp
                                         instead of the mods.
                  --calibration-runs <n> Reference runs per baseline. Default: 3
                  --repeats <n>          Re-measurements when a result is unclear. Default: 3
                  --threshold <0..1>     How much of the total loss a mod must cause to be
                                         blamed. Default: 0.5
                  --render-distance <n>  Default: 12
                  --resolution <WxH>     Default: 1280x720
                  --memory <MB>          Default: 4096

                ENVIRONMENT
                  --instance <id>        Prism instance to use. Default: GoonDebug
                  --player <name>        Offline player name. Default: GoonDebug
                  --prism-dir <path>     Override Prism's data directory.
                  --prism-exe <path>     Override the Prism executable.
                  --java <path>          Java runtime for Minecraft.
                  --report-dir <path>    Where to write reports. Default: goondebug-reports
                """;
    }
}
