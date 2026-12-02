package org.goonclient.goondebug.run;

import org.goonclient.goondebug.bisect.Sets;
import org.goonclient.goondebug.bisect.TestOutcome;
import org.goonclient.goondebug.mods.Activator;
import org.goonclient.goondebug.mods.ModStateManager;
import org.goonclient.goondebug.util.Log;
import org.goonclient.goondebug.util.Progress;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

public final class TestExecutor {

    public record Measured(TestOutcome outcome,
                           double averageFps,
                           List<Double> samples,
                           List<ProbeReport> reports,
                           String note) {
    }

    private final ModStateManager state;
    private final Activator activator;
    private final GameRunner runner;
    private final RunSettings settings;
    private final int maxRepeats;

    private FpsOracle oracle;
    private int runCounter;

    private Progress progress = Progress.NONE;
    private int expectedRuns;

    private double worstWithinRunSwing;

    public TestExecutor(ModStateManager state, Activator activator, GameRunner runner,
                        RunSettings settings, int maxRepeats) {
        this.state = state;
        this.activator = activator;
        this.runner = runner;
        this.settings = settings;
        this.maxRepeats = Math.max(1, maxRepeats);
    }

    public void useOracle(FpsOracle oracle) {
        this.oracle = oracle;
    }

    public void reportTo(Progress progress, int expectedRuns) {
        this.progress = progress;
        this.expectedRuns = expectedRuns;
    }

    public int runsExecuted() {
        return runCounter;
    }

    public double worstWithinRunSwing() {
        return worstWithinRunSwing;
    }

    public List<Double> calibrationSamples(String label, Collection<String> requested, int repeats)
            throws IOException {
        return calibrationSamples(label, requested, repeats, true);
    }

    private static final double INSTABILITY_LIMIT = 0.25;

    private static final int MAX_EXTRA_CALIBRATION_RUNS = 3;

    public static final double UNSTABLE_WINDOW = 0.25;

    public List<Double> calibrationSamples(String label, Collection<String> requested, int repeats,
                                           boolean includePinned) throws IOException {
        List<Double> samples = new ArrayList<>();
        for (int i = 1; i <= repeats; i++) {
            collect(samples, label, i, repeats, requested, includePinned);
        }

        int extra = 0;
        while (extra < MAX_EXTRA_CALIBRATION_RUNS
                && samples.size() >= 2
                && FpsOracle.instability(samples) > INSTABILITY_LIMIT) {
            extra++;
            Log.warn(String.format(Locale.ROOT,
                    "  %s runs disagree by %.0f%%; taking another sample (%d of %d)",
                    label, 100 * FpsOracle.instability(samples), extra, MAX_EXTRA_CALIBRATION_RUNS));
            collect(samples, label + "-extra", extra, MAX_EXTRA_CALIBRATION_RUNS, requested, includePinned);
        }

        if (samples.size() >= 2) {
            double instability = FpsOracle.instability(samples);
            if (instability > INSTABILITY_LIMIT) {
                Log.warn(String.format(Locale.ROOT,
                        "  %s is still unstable after %d runs (%.0f%% spread); using the median of %s",
                        label, samples.size(), 100 * instability, format(samples)));
            } else {
                Log.info(String.format(Locale.ROOT, "  %s settled at %.1f FPS (median of %d runs)",
                        label, FpsOracle.median(samples), samples.size()));
            }
        }
        return samples;
    }

    private void collect(List<Double> samples, String label, int index, int total,
                         Collection<String> requested, boolean includePinned) throws IOException {
        GameRunner.Attempt attempt = runOnce(label + "-" + index, requested, includePinned);
        if (attempt.succeeded()) {
            samples.add(attempt.report().averageFps());
            Log.info(String.format(Locale.ROOT, "  %s run %d/%d: %s",
                    label, index, total, attempt.report().summary()));
            noteWithinRunSwing(attempt.report());
        } else {
            Log.warn("  " + label + " run " + index + "/" + total + " produced nothing usable: "
                    + attempt.failure());
        }
    }

    private void noteWithinRunSwing(ProbeReport report) {
        double median = report.medianFps();
        if (!Double.isFinite(median) || median <= 0 || !Double.isFinite(report.stdDevFps())) {
            return;
        }
        double variation = report.stdDevFps() / median;
        if (variation > worstWithinRunSwing) {
            worstWithinRunSwing = variation;
        }
        if (variation > UNSTABLE_WINDOW) {
            Log.warn(String.format(Locale.ROOT,
                    "  this run was still moving (%.0f to %.0f FPS, variation %.2f);"
                            + " the window is shorter than whatever is settling",
                    report.minFps(), report.maxFps(), variation));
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
        return sb.append(']').toString();
    }

    public Measured measure(String label, Collection<String> requested) throws IOException {
        if (oracle == null) {
            throw new IllegalStateException("the oracle must be calibrated before measuring");
        }

        List<Double> samples = new ArrayList<>();
        List<ProbeReport> reports = new ArrayList<>();
        int unusable = 0;

        for (int attemptNumber = 1; attemptNumber <= maxRepeats; attemptNumber++) {
            GameRunner.Attempt attempt = runOnce(label + "-" + attemptNumber, requested, true);

            if (!attempt.succeeded()) {
                unusable++;
                Log.warn("  run produced no measurement: " + attempt.failure());
                if (unusable >= 2) {
                    return new Measured(TestOutcome.INDETERMINATE, Double.NaN, samples, reports,
                            "no usable measurement: " + attempt.failure());
                }
                continue;
            }

            reports.add(attempt.report());
            samples.add(attempt.report().averageFps());

            double average = FpsOracle.median(samples);
            FpsOracle.Verdict verdict = oracle.judge(average);

            Log.info(String.format(Locale.ROOT, "  measured %.1f FPS (avg of %d) -> %s",
                    average, samples.size(), verdict));

            if (verdict != FpsOracle.Verdict.AMBIGUOUS) {
                return new Measured(verdict == FpsOracle.Verdict.FAIL ? TestOutcome.FAIL : TestOutcome.GOOD,
                        average, samples, reports, null);
            }
            if (attemptNumber < maxRepeats) {
                Log.info("  too close to the threshold to call; measuring again");
            }
        }

        if (samples.isEmpty()) {
            return new Measured(TestOutcome.INDETERMINATE, Double.NaN, samples, reports,
                    "every run failed to produce a measurement");
        }
        double average = FpsOracle.median(samples);
        return new Measured(TestOutcome.INDETERMINATE, average, samples, reports,
                String.format(Locale.ROOT,
                        "stayed within %.1f FPS of the %.1f FPS threshold across %d runs",
                        oracle.deadBand(), oracle.threshold(), samples.size()));
    }

    private GameRunner.Attempt runOnce(String label, Collection<String> requested, boolean includePinned)
            throws IOException {
        Set<String> effective = state.effectiveSet(requested, includePinned);
        int changed = activator.activate(effective);

        runCounter++;
        String runId = "run" + runCounter + "-" + label;
        Log.info("run " + runCounter + " (" + label + "): " + effective.size()
                + " mods enabled, " + changed + " jar(s) toggled");
        Log.debug("  set: " + Sets.format(effective));

        progress.runs(runCounter - 1, Math.max(expectedRuns, runCounter));

        GameRunner.Attempt attempt = runner.run(runId, settings);
        if (attempt.report() != null) {
            verifyApplied(effective, attempt.report());
        }
        progress.runs(runCounter, Math.max(expectedRuns, runCounter));
        return attempt;
    }

    private void verifyApplied(Set<String> intended, ProbeReport report) {
        Set<String> unexpected = new TreeSet<>();
        for (String modId : state.allModIds()) {
            if (!intended.contains(modId) && report.enabledMods().contains(modId)) {
                unexpected.add(modId);
            }
        }
        if (!unexpected.isEmpty()) {
            Log.warn("  the game loaded " + unexpected.size()
                    + " mod(s) that this test disabled: " + Sets.format(unexpected));
            Log.warn("  (a mod bundled inside another jar can legitimately look like this)");
        }
    }
}
