package org.goonclient.goondebug.run;

import java.util.List;
import java.util.Locale;

public final class FpsOracle {

    public enum Verdict {
        GOOD,
        FAIL,
        AMBIGUOUS
    }

    private final double baselineFps;
    private final double degradedFps;
    private final double noiseFps;
    private final double threshold;
    private final double deadBand;

    private FpsOracle(double baselineFps, double degradedFps, double noiseFps,
                      double threshold, double deadBand) {
        this.baselineFps = baselineFps;
        this.degradedFps = degradedFps;
        this.noiseFps = noiseFps;
        this.threshold = threshold;
        this.deadBand = deadBand;
    }

    public static FpsOracle calibrate(List<Double> baselineSamples,
                                      List<Double> degradedSamples,
                                      double thresholdFraction,
                                      double noiseMultiplier,
                                      double minimumDeadBand) {
        double baseline = median(baselineSamples);
        double degraded = median(degradedSamples);

        double noise = Math.max(spread(baselineSamples), spread(degradedSamples));
        if (!Double.isFinite(noise) || noise <= 0) {
            noise = baseline * 0.02;
        }

        double threshold = degraded + thresholdFraction * (baseline - degraded);
        double deadBand = Math.max(minimumDeadBand, noiseMultiplier * noise);

        return new FpsOracle(baseline, degraded, noise, threshold, deadBand);
    }

    public Verdict judge(double fps) {
        if (fps < threshold - deadBand) {
            return Verdict.FAIL;
        }
        if (fps > threshold + deadBand) {
            return Verdict.GOOD;
        }
        return Verdict.AMBIGUOUS;
    }

    public boolean hasDetectableRegression(double minimumGapFps, double minimumGapFraction) {
        double gap = baselineFps - degradedFps;
        double relative = baselineFps > 0 ? gap / baselineFps : 0;
        return gap >= Math.max(minimumGapFps, noiseFps * 2)
                && relative >= minimumGapFraction;
    }

    public double baselineFps() {
        return baselineFps;
    }

    public double degradedFps() {
        return degradedFps;
    }

    public double gapFps() {
        return baselineFps - degradedFps;
    }

    public double threshold() {
        return threshold;
    }

    public double deadBand() {
        return deadBand;
    }

    public double noiseFps() {
        return noiseFps;
    }

    public String describe() {
        return String.format(Locale.ROOT,
                "baseline %.1f FPS, full pack %.1f FPS, run-to-run noise +/-%.1f; "
                        + "a run counts as degraded below %.1f FPS (ambiguous within +/-%.1f)",
                baselineFps, degradedFps, noiseFps, threshold, deadBand);
    }

    public static double median(List<Double> values) {
        if (values.isEmpty()) {
            return Double.NaN;
        }
        List<Double> sorted = new java.util.ArrayList<>(values);
        java.util.Collections.sort(sorted);
        int n = sorted.size();
        return n % 2 == 1 ? sorted.get(n / 2) : (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
    }

    public static double spread(List<Double> values) {
        if (values.size() < 2) {
            return Double.NaN;
        }
        if (values.size() == 2) {
            return Math.abs(values.get(0) - values.get(1)) / 2.0;
        }
        double centre = median(values);
        List<Double> deviations = new java.util.ArrayList<>();
        for (double v : values) {
            deviations.add(Math.abs(v - centre));
        }
        return 1.4826 * median(deviations);
    }

    public static double instability(List<Double> values) {
        if (values.size() < 2) {
            return 0.0;
        }
        double centre = median(values);
        if (centre <= 0) {
            return Double.POSITIVE_INFINITY;
        }
        double min = java.util.Collections.min(values);
        double max = java.util.Collections.max(values);
        return (max - min) / centre;
    }

    public static double mean(List<Double> values) {
        if (values.isEmpty()) {
            return Double.NaN;
        }
        double total = 0;
        for (double v : values) {
            total += v;
        }
        return total / values.size();
    }

    public static double stdDev(List<Double> values) {
        if (values.size() < 2) {
            return Double.NaN;
        }
        double mean = mean(values);
        double sum = 0;
        for (double v : values) {
            double d = v - mean;
            sum += d * d;
        }
        return Math.sqrt(sum / (values.size() - 1));
    }
}
