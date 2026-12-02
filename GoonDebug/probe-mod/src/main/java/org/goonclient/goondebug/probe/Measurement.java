package org.goonclient.goondebug.probe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class Measurement {

    static final class Result {
        double averageFps;
        double medianFps;
        double minFps;
        double maxFps;
        double stdDevFps;
        int secondsSampled;

        long frameSamples;
        double onePercentLowFps;
        double pointOnePercentLowFps;
        double medianFrameTimeMs;
        double p99FrameTimeMs;
        double maxFrameTimeMs;
    }

    private final List<Integer> perSecondFps = new ArrayList<>();

    private long[] frameTimes = new long[1 << 14];
    private int frameTimeCount;

    void addFpsSample(int fps) {
        if (fps >= 0) {
            perSecondFps.add(fps);
        }
    }

    void addFrameTime(long nanos) {
        if (nanos <= 0) {
            return;
        }
        if (frameTimeCount == frameTimes.length) {
            if (frameTimes.length >= (1 << 22)) {
                return;
            }
            frameTimes = Arrays.copyOf(frameTimes, frameTimes.length * 2);
        }
        frameTimes[frameTimeCount++] = nanos;
    }

    boolean hasFpsSamples() {
        return !perSecondFps.isEmpty();
    }

    List<Integer> perSecondSeries() {
        return perSecondFps;
    }

    Result reduce() {
        Result r = new Result();
        r.secondsSampled = perSecondFps.size();
        r.frameSamples = frameTimeCount;

        if (!perSecondFps.isEmpty()) {
            double[] values = new double[perSecondFps.size()];
            for (int i = 0; i < values.length; i++) {
                values[i] = perSecondFps.get(i);
            }
            r.averageFps = mean(values);
            r.stdDevFps = stdDev(values, r.averageFps);

            double[] sorted = values.clone();
            Arrays.sort(sorted);
            r.medianFps = sorted[indexAt(sorted.length, 50.0)];
            r.minFps = sorted[0];
            r.maxFps = sorted[sorted.length - 1];
        }

        if (frameTimeCount > 0) {
            long[] sorted = Arrays.copyOf(frameTimes, frameTimeCount);
            Arrays.sort(sorted);

            r.medianFrameTimeMs = sorted[sorted.length / 2] / 1_000_000.0;
            r.maxFrameTimeMs = sorted[sorted.length - 1] / 1_000_000.0;
            r.p99FrameTimeMs = sorted[indexAt(sorted.length, 99.0)] / 1_000_000.0;

            r.onePercentLowFps = lowFps(sorted, 0.01);
            r.pointOnePercentLowFps = lowFps(sorted, 0.001);
        }

        return r;
    }

    private static double lowFps(long[] sortedAscending, double fraction) {
        int count = (int) Math.ceil(sortedAscending.length * fraction);
        if (count <= 0) {
            return 0.0;
        }
        long total = 0L;
        for (int i = sortedAscending.length - count; i < sortedAscending.length; i++) {
            total += sortedAscending[i];
        }
        double meanNanos = (double) total / count;
        return meanNanos > 0 ? 1_000_000_000.0 / meanNanos : 0.0;
    }

    private static int indexAt(int length, double percentile) {
        int index = (int) Math.round((percentile / 100.0) * (length - 1));
        return Math.max(0, Math.min(length - 1, index));
    }

    private static double mean(double[] values) {
        double total = 0.0;
        for (double v : values) {
            total += v;
        }
        return total / values.length;
    }

    private static double stdDev(double[] values, double mean) {
        if (values.length < 2) {
            return 0.0;
        }
        double sum = 0.0;
        for (double v : values) {
            double d = v - mean;
            sum += d * d;
        }
        return Math.sqrt(sum / (values.length - 1));
    }
}
