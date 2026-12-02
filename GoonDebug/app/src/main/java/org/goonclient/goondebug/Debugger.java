package org.goonclient.goondebug;

import org.goonclient.goondebug.bench.BenchmarkWorld;
import org.goonclient.goondebug.bisect.BinarySearch;
import org.goonclient.goondebug.bisect.Sets;
import org.goonclient.goondebug.mods.Activator;
import org.goonclient.goondebug.mods.DependencyResolver;
import org.goonclient.goondebug.mods.ModJar;
import org.goonclient.goondebug.mods.ModScanner;
import org.goonclient.goondebug.mods.ModStateManager;
import org.goonclient.goondebug.pack.GoonClientCatalog;
import org.goonclient.goondebug.pack.GoonClientSettings;
import org.goonclient.goondebug.pack.PackInstaller;
import org.goonclient.goondebug.prism.ComponentResolver;
import org.goonclient.goondebug.prism.PrismInstallation;
import org.goonclient.goondebug.prism.PrismInstance;
import org.goonclient.goondebug.report.Findings;
import org.goonclient.goondebug.report.ReportWriter;
import org.goonclient.goondebug.run.FpsOracle;
import org.goonclient.goondebug.run.GameRunner;
import org.goonclient.goondebug.run.RunSettings;
import org.goonclient.goondebug.run.TestExecutor;
import org.goonclient.goondebug.util.Cancellation;
import org.goonclient.goondebug.util.Log;
import org.goonclient.goondebug.util.Progress;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public final class Debugger {

    private final Config config;
    private final Progress progress;
    private final Cancellation cancellation;
    private final Findings findings = new Findings();

    private PrismInstallation prism;
    private PrismInstance instance;
    private DependencyResolver resolver;
    private ModStateManager state;
    private Activator activator;
    private TestExecutor executor;
    private FpsOracle oracle;
    private GameRunner runner;

    private final Map<String, String> bundleByModId = new TreeMap<>();

    private Set<String> hiddenFileNames = Set.of();

    private int estimatedRuns;
    private Instant startedAt;
    private Path reportPath;

    public Debugger(Config config) {
        this(config, Progress.NONE, Cancellation.NONE);
    }

    public Debugger(Config config, Progress progress, Cancellation cancellation) {
        this.config = config;
        this.progress = progress;
        this.cancellation = cancellation;
    }

    public Findings findings() {
        return findings;
    }

    public Path reportPath() {
        return reportPath;
    }

    public int run() throws IOException {
        Instant started = Instant.now();
        startedAt = started;
        findings.startedAt = started;

        try {
            return investigate(started);
        } catch (Cancellation.Cancelled stopped) {
            Log.section("Stopped");
            findings.finishedAt = Instant.now();
            if (executor != null) {
                findings.totalRuns = executor.runsExecuted();
            }
            restoreInstance();
            Log.info("Stopped after " + (executor == null ? 0 : executor.runsExecuted())
                    + " measured runs. Every mod is back on.");
            progress.phase("Stopped");
            return 130;
        }
    }

    private int investigate(Instant started) throws IOException {
        setUp();
        if (config.setupOnly) {
            Log.section("Setup complete");
            Log.info("The instance is ready at " + instance.root());
            Log.info("Re-run without --setup-only to start the search.");
            return 0;
        }

        loadMods();
        estimateDuration();
        cancellation.check();

        if (config.dryRun) {
            describePlan();
            return 0;
        }

        if (!calibrate()) {
            findings.finishedAt = Instant.now();
            writeReports();
            restoreInstance();
            return 0;
        }

        search();

        findings.finishedAt = Instant.now();
        findings.totalRuns = executor.runsExecuted();
        writeReports();
        restoreInstance();

        Log.section("Done");
        Log.info("Took " + humanDuration(Duration.between(started, findings.finishedAt))
                + " over " + findings.totalRuns + " measured runs.");
        return findings.culprits.isEmpty() ? 0 : 1;
    }


    private void setUp() throws IOException {
        Preflight.requireOk(config);
        cancellation.check();

        progress.phase("Setting up");
        Log.section("Setting up");
        prism = PrismInstallation.locate(config.prismDir, config.prismExe);

        GoonClientCatalog catalog = GoonClientCatalog.fetch(config.baseUrl);
        String minecraftVersion = config.minecraftVersion != null
                ? config.minecraftVersion
                : catalog.latestVersion(config.loader);
        if (minecraftVersion == null) {
            throw new IOException("the GoonClient catalogue offers nothing for loader '" + config.loader + "'");
        }
        if (catalog.bundles(minecraftVersion, config.loader).isEmpty()) {
            throw new IOException("no GoonClient bundles for Minecraft " + minecraftVersion
                    + " on " + config.loader + "; available: " + catalog.minecraftVersions());
        }
        Log.info("using Minecraft " + minecraftVersion + " (" + config.loader + ")");
        findings.minecraftVersion = minecraftVersion;

        ComponentResolver resolverForComponents = new ComponentResolver(prism);
        instance = PrismInstance.createOrUpdate(prism, config.instanceId, "GoonDebug",
                minecraftVersion, "0.19.3", config.memoryMegabytes,
                config.windowWidth, config.windowHeight, config.javaPath,
                resolverForComponents.resolveFabric(minecraftVersion, "0.19.3"));
        PrismInstance.ensureListed(prism, config.instanceId);

        progress.phase("Installing the GoonClient modpack");
        Log.section("Installing the GoonClient modpack");
        List<String> ordered = new ArrayList<>(List.of(Config.PERFORMANCE_BUNDLE));
        for (String bundle : config.bundles) {
            if (!ordered.contains(bundle)) {
                ordered.add(bundle);
            }
        }

        PackInstaller.InstallResult installed = PackInstaller.install(
                instance, catalog, minecraftVersion, config.loader, ordered, config.exclusions);
        PackInstaller.installProbe(instance);

        String loaderVersion = installed.loaderVersion() != null ? installed.loaderVersion() : "0.19.3";
        instance = PrismInstance.createOrUpdate(prism, config.instanceId, "GoonDebug",
                minecraftVersion, loaderVersion, config.memoryMegabytes,
                config.windowWidth, config.windowHeight, config.javaPath,
                resolverForComponents.resolveFabric(minecraftVersion, loaderVersion));

        findings.loaderVersion = loaderVersion;
        findings.excluded = installed.excluded();
        findings.bundles = ordered;
        this.installedBundleByFileName = installed.bundleByFileName();
        this.hiddenFileNames = installed.hiddenFileNames();

        copyUserSettings(minecraftVersion);
        instance.rememberOptionsBaseline();

        runner = new GameRunner(prism, instance, progress, cancellation);
        prepareWorld();
    }

    private Map<String, String> installedBundleByFileName = Map.of();

    private void copyUserSettings(String minecraftVersion) {
        if (!config.copySettings) {
            Log.info("not copying your GoonClient settings (--no-goonclient-settings)");
            return;
        }
        Path launcherDir = GoonClientSettings.findDataDir(config.goonClientDir);
        if (launcherDir == null) {
            Log.info("no GoonClient installation found; measuring with default settings");
            return;
        }
        GoonClientSettings.Source source = GoonClientSettings.locate(
                launcherDir, minecraftVersion, config.loader);
        if (source == null) {
            Log.info("GoonClient is installed but has no settings for Minecraft "
                    + minecraftVersion + "; measuring with default settings");
            return;
        }
        try {
            int copied = GoonClientSettings.copyInto(instance, source);
            findings.settingsSource = source.describe();
            Log.info("copied " + copied + " settings file(s) from " + source.describe());
        } catch (IOException e) {
            Log.warn("could not copy your GoonClient settings: " + e.getMessage());
        }
    }

    private void prepareWorld() throws IOException {
        if (config.dryRun) {
            Log.info("dry run: no world is needed, nothing will be made");
            return;
        }
        if (config.serverAddress != null && !config.serverAddress.isBlank()) {
            Log.info("measuring on server " + config.serverAddress + "; no local world needed");
            return;
        }
        if (config.copyWorldFrom != null) {
            BenchmarkWorld.copyExisting(instance, config.copyWorldFrom, config.worldName);
            return;
        }
        progress.phase("Making the benchmark world");
        BenchmarkWorld.ensure(instance, runner, runSettings());
    }

    private RunSettings runSettings() {
        return new RunSettings(
                config.warmupSeconds, config.measureSeconds, config.worldTimeoutSeconds,
                config.renderDistance, config.simulationDistance,
                config.worldName, config.worldSeed, config.serverAddress,
                config.playerName, false);
    }


    private void loadMods() throws IOException {
        progress.phase("Reading the mod list");
        Log.section("Reading the mod list");
        List<ModJar> mods = ModScanner.scan(instance.modsDir());
        if (mods.isEmpty()) {
            throw new IOException("no mods were found in " + instance.modsDir());
        }

        resolver = new DependencyResolver(mods);
        resolver.logSummary();
        state = new ModStateManager(mods, resolver);
        activator = new Activator(state, resolver);

        Set<String> hiddenModIds = new TreeSet<>();
        for (ModJar mod : mods) {
            String jarName = mod.baseFileName() + ".jar";
            String bundle = installedBundleByFileName.get(jarName);
            if (bundle != null) {
                bundleByModId.put(mod.id(), bundle);
            }
            if (hiddenFileNames.contains(jarName)) {
                hiddenModIds.add(mod.id());
            }
        }

        Set<String> pinned = new TreeSet<>(state.pinOn("goondebug-probe"));

        int performanceMods = 0;
        for (ModJar mod : mods) {
            if (Config.PERFORMANCE_BUNDLE.equals(bundleByModId.get(mod.id()))) {
                pinned.addAll(state.pinOn(mod.id()));
                performanceMods++;
            }
        }

        for (String modId : hiddenModIds) {
            pinned.addAll(state.pinOn(modId));
        }

        Set<String> candidates = state.searchCandidates();
        Log.info(mods.size() + " mods installed");
        Log.info(pinned.size() + " pinned on for every run: " + performanceMods
                + " performance, " + hiddenModIds.size() + " hidden, plus their dependencies"
                + " and the probe");
        Log.info(candidates.size() + " mods will be searched");
        Log.debug("candidates: " + Sets.format(candidates));

        Map<String, List<String>> unsatisfied = resolver.unsatisfiedDependencies(state.activatable());
        if (!unsatisfied.isEmpty()) {
            Log.warn(unsatisfied.size() + " mod(s) declare dependencies nothing provides:");
            unsatisfied.forEach((modId, missing) ->
                    Log.warn("  " + modId + " needs " + String.join(", ", missing)));
            Log.warn("these are usually optional integrations and are safe to ignore");
        }

        findings.totalMods = mods.size();
        findings.hiddenMods = new ArrayList<>(hiddenModIds);
        findings.pinnedMods = new ArrayList<>(pinned);
        findings.searchedMods = new ArrayList<>(candidates);
        findings.modNames = new LinkedHashMap<>();
        for (ModJar mod : mods) {
            findings.modNames.put(mod.id(), mod.name() + " " + mod.version());
        }
    }

    private void describePlan() {
        Log.section("Dry run: this is what would be measured");

        Map<String, List<String>> byBundle = new TreeMap<>();
        for (String modId : state.searchCandidates()) {
            byBundle.computeIfAbsent(bundleByModId.getOrDefault(modId, "unknown"),
                    key -> new ArrayList<>()).add(modId);
        }

        Log.blank();
        Log.info("Pinned on for every run (" + state.pinned().size() + " mods):");
        for (String modId : state.pinned()) {
            ModJar mod = resolver.get(modId);
            Log.raw(String.format("    %-32s %s", modId,
                    mod == null ? "" : mod.name() + " " + mod.version()));
        }

        Log.blank();
        Log.info("Search candidates by bundle:");
        byBundle.forEach((bundle, modIds) -> {
            Log.raw("  " + bundle + " (" + modIds.size() + ")");
            for (String modId : modIds) {
                ModJar mod = resolver.get(modId);
                Log.raw(String.format("    %-32s %s", modId,
                        mod == null ? "" : mod.name() + " " + mod.version()));
            }
        });

        Log.blank();
        Log.info("No game was launched. Re-run without --dry-run to start measuring.");
    }

    private void estimateDuration() {
        estimatedRuns = config.estimatedRuns(state.searchCandidates().size());
        int estimate = estimatedRuns * config.secondsPerRun();

        Log.blank();
        Log.info("Each measured run takes about " + config.secondsPerRun() + "s.");
        Log.info("Expect roughly " + humanDuration(Duration.ofSeconds(estimate))
                + " to find the first culprit (" + estimatedRuns + " runs or so).");
        Log.info("You can leave this running and go do something else.");
        progress.runs(0, estimatedRuns);
    }

    private String pace() {
        int done = executor == null ? 0 : executor.runsExecuted();
        Duration elapsed = Duration.between(startedAt, Instant.now());
        StringBuilder sb = new StringBuilder();
        sb.append("run ").append(done + 1).append(" of about ").append(Math.max(estimatedRuns, done + 1));
        sb.append(", ").append(humanDuration(elapsed)).append(" elapsed");
        if (done > 0 && estimatedRuns > done) {
            long perRun = elapsed.toSeconds() / done;
            sb.append(", about ").append(humanDuration(Duration.ofSeconds(perRun * (estimatedRuns - done))))
                    .append(" left");
        }
        return sb.toString();
    }


    private boolean calibrate() throws IOException {
        progress.phase("Calibrating against your machine");
        Log.section("Calibrating against your machine");

        executor = new TestExecutor(state, activator, runner, runSettings(), config.maxRepeats);
        executor.reportTo(progress, estimatedRuns);

        progress.detail("measuring Minecraft with no mods (1 of 3 references)");
        Log.info("1/3 measuring Minecraft with no mods but the probe");
        List<Double> vanilla = executor.calibrationSamples("vanilla", List.of("goondebug-probe"),
                config.calibrationRuns, false);

        progress.detail("measuring the performance mods only (2 of 3 references)");
        Log.info("2/3 measuring the performance mods only (the healthy baseline)");
        List<Double> baseline = executor.calibrationSamples("baseline", state.pinned(),
                config.calibrationRuns);

        progress.detail("measuring the full modpack (3 of 3 references)");
        Log.info("3/3 measuring the full modpack");
        List<Double> full = executor.calibrationSamples("full", state.allModIds(),
                config.calibrationRuns);

        if (baseline.isEmpty() || full.isEmpty()) {
            throw new IOException("""
                    Calibration could not measure the game.
                    Check the launch logs in the instance's goondebug folder; the most common
                    causes are Prism failing to launch the instance and the world never loading.""");
        }

        oracle = FpsOracle.calibrate(baseline, full, config.thresholdFraction,
                config.noiseMultiplier, config.minimumDeadBandFps);
        executor.useOracle(oracle);

        findings.vanillaSamples = vanilla;
        findings.baselineSamples = baseline;
        findings.fullPackSamples = full;
        findings.worstInstability = Math.max(FpsOracle.instability(baseline), FpsOracle.instability(full));
        findings.vanillaFps = vanilla.isEmpty() ? Double.NaN : FpsOracle.median(vanilla);
        findings.baselineFps = oracle.baselineFps();
        findings.fullPackFps = oracle.degradedFps();
        findings.threshold = oracle.threshold();
        findings.deadBand = oracle.deadBand();
        findings.noiseFps = oracle.noiseFps();

        Log.blank();
        Log.info(oracle.describe());

        if (Double.isFinite(findings.vanillaFps)) {
            double performanceCost = findings.vanillaFps - findings.baselineFps;
            Log.info(String.format(Locale.ROOT, "unmodded reference: %.1f FPS", findings.vanillaFps));
            if (performanceCost > Math.max(config.minimumGapFps, oracle.noiseFps() * 2)) {
                findings.performanceModsCost = performanceCost;
                Log.warn(String.format(Locale.ROOT,
                        "the pinned performance mods cost %.1f FPS against unmodded Minecraft;"
                                + " they are the baseline here and were never candidates",
                        performanceCost));
            }
        }

        findings.withinRunSwing = executor.worstWithinRunSwing();

        if (findings.withinRunSwing > TestExecutor.UNSTABLE_WINDOW) {
            Log.section("The measurement window is too short");
            Log.warn(String.format(Locale.ROOT,
                    "Within a single run the frame rate varied by %.0f%% of its median.",
                    100 * findings.withinRunSwing));
            Log.info(String.format(Locale.ROOT, """
                    Something in this configuration makes the frame rate rise and fall over tens of
                    seconds, so a %ds window catches an arbitrary part of that movement and two
                    identical runs disagree. Re-run with a longer window, for example:

                        --measure 150 --warmup 60

                    so each reading spans several of those cycles.""", config.measureSeconds));
            findings.conclusion = Findings.Conclusion.UNSTABLE;
            findings.totalRuns = executor.runsExecuted();
            return false;
        }

        if (findings.worstInstability > 0.25) {
            Log.section("Measurements were not repeatable");
            Log.warn(String.format(Locale.ROOT,
                    "Identical runs disagreed by up to %.0f%%. Baseline runs: %s. Full-pack runs: %s.",
                    100 * findings.worstInstability, format(baseline), format(full)));
            Log.info("""
                    Readings this inconsistent cannot single out a mod, so no mod is named
                    here. Something outside the modpack is disturbing the frame rate: another
                    program competing for the GPU, the window being covered or minimised, or the
                    machine thermal throttling. Close other GPU-heavy applications, leave the
                    Minecraft window visible, and run it again.""");
            findings.conclusion = Findings.Conclusion.UNSTABLE;
            findings.totalRuns = executor.runsExecuted();
            return false;
        }

        if (!oracle.hasDetectableRegression(config.minimumGapFps, config.minimumGapFraction)) {
            Log.section("No mod-caused FPS problem found");
            Log.info(String.format(Locale.ROOT,
                    "Removing everything except the performance mods changed the frame rate by only"
                            + " %.1f FPS (%.1f%%), which is within this machine's run-to-run noise of"
                            + " +/-%.1f FPS.",
                    oracle.gapFps(), 100 * oracle.gapFps() / Math.max(1, oracle.baselineFps()),
                    oracle.noiseFps()));
            Log.info("Nothing in the pack stands out as the cause, so there is nothing to search.");
            findings.conclusion = Findings.Conclusion.NO_REGRESSION;
            findings.totalRuns = executor.runsExecuted();
            return false;
        }

        Log.info(String.format(Locale.ROOT,
                "Removing the non-performance mods gains %.1f FPS, so there is something to find.",
                oracle.gapFps()));
        return true;
    }


    private void search() throws IOException {
        int round = 1;
        while (true) {
            cancellation.check();
            Set<String> candidates = state.searchCandidates();
            if (candidates.isEmpty()) {
                Log.info("no candidates left to search");
                break;
            }

            String label = round > 1 ? "Narrowing down (round " + round + ")" : "Narrowing down";
            progress.phase(label);
            Log.section(label);
            Log.info("halving " + candidates.size() + " mods; about "
                    + (int) Math.ceil(Math.log(Math.max(2, candidates.size())) / Math.log(2))
                    + " launches to name one");

            BinarySearch search = new BinarySearch(candidates);
            runRound(search, round);

            String culprit = search.culprit();
            if (culprit == null) {
                explainEmptyRound(search, round);
                break;
            }
            recordCulprit(search, culprit, round);

            if (!config.findAll) {
                break;
            }
            state.markProblematic(Set.of(culprit));
            round++;
        }

        if (findings.conclusion == null) {
            findings.conclusion = findings.culprits.isEmpty()
                    ? Findings.Conclusion.DIFFUSE
                    : Findings.Conclusion.FOUND;
        }
    }

    private void runRound(BinarySearch search, int round) throws IOException {
        BinarySearch.Plan plan;
        while ((plan = search.next()) != null) {
            cancellation.check();

            Log.blank();
            Log.info("test " + (search.testsRun() + 1) + " of about " + search.estimatedTests()
                    + " (" + describe(plan) + ", " + plan.modIds().size() + " mods)");
            Log.info(pace());
            progress.detail(describe(plan) + " - " + pace());

            TestExecutor.Measured measured = executor.measure(
                    "t" + (search.testsRun() + 1), plan.modIds());

            if (measured.note() != null) {
                Log.warn("  " + measured.note());
            }
            Log.info("  verdict: " + measured.outcome());

            findings.tests.add(new Findings.TestRecord(
                    round, plan.kind().name(), plan.modIds().size(), measured.averageFps(),
                    measured.outcome().name(), measured.note()));

            search.record(measured.outcome());
        }
        Log.debug("round " + round + " finished: " + search.explanation());
    }

    private void explainEmptyRound(BinarySearch search, int round) {
        if (search.outcome() == BinarySearch.Outcome.UNMEASURABLE) {
            Log.section("The search could not continue");
            Log.warn("""
                    Both halves of a split failed to produce a usable measurement, so there is
                    no way to tell which of them holds the problem. That normally means two
                    different mods each break the run in their own way.""");
            findings.conclusion = Findings.Conclusion.HALTED;
            return;
        }
        if (round == 1) {
            Log.section("Search finished without naming a mod");
            Log.info("""
                    The frame rate difference was real during calibration, but no half of the mod
                    list reproduced it on its own. That usually means the cost is spread thinly
                    across many mods rather than caused by one.""");
            findings.conclusion = Findings.Conclusion.DIFFUSE;
        }
    }

    private void recordCulprit(BinarySearch search, String modId, int round) {
        Log.section("Found the culprit");
        ModJar mod = resolver.get(modId);
        String bundle = bundleByModId.getOrDefault(modId, "unknown");
        String label = mod != null ? mod.name() + " " + mod.version() : modId;
        Log.info("  " + modId + "  -  " + label + "  [" + bundle + " bundle]");

        boolean alone = search.culpritAloneReproduces();
        Log.info(alone
                ? "  It costs frames on its own, with nothing but the performance mods alongside it."
                : "  On its own it measured fine; it costs frames alongside the rest of the pack.");

        findings.culprits.add(new Findings.Culprit(modId, label, bundle, round, alone));
        findings.roundsRun = round;
    }

    private static String describe(BinarySearch.Plan plan) {
        return switch (plan.kind()) {
            case HALF -> "halving what is left";
            case OTHER_HALF -> "trying the other half instead";
            case VERIFICATION -> "measuring the suspect on its own";
        };
    }


    private void writeReports() throws IOException {
        Files.createDirectories(config.reportDir);
        reportPath = ReportWriter.write(findings, config, instance, config.reportDir);
    }

    private void restoreInstance() {
        try {
            if (activator != null) {
                activator.enableAll();
                Log.info("re-enabled every mod in the instance");
            }
        } catch (IOException e) {
            Log.warn("could not re-enable every mod: " + e.getMessage());
        }
    }

    private static String format(List<Double> samples) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < samples.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(String.format(Locale.ROOT, "%.0f", samples.get(i)));
        }
        return sb.append(" FPS]").toString();
    }

    static String humanDuration(Duration duration) {
        long totalMinutes = duration.toMinutes();
        if (totalMinutes < 60) {
            return totalMinutes + " min";
        }
        return totalMinutes / 60 + " h " + totalMinutes % 60 + " min";
    }
}
