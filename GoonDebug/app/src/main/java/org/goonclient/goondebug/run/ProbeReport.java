package org.goonclient.goondebug.run;

import org.goonclient.goondebug.util.Json;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public final class ProbeReport {

    public static final String STATUS_OK = "OK";

    private final String runId;
    private final String status;
    private final String message;
    private final String phase;
    private final String minecraftVersion;
    private final double averageFps;
    private final double medianFps;
    private final double minFps;
    private final double maxFps;
    private final double stdDevFps;
    private final double onePercentLowFps;
    private final double pointOnePercentLowFps;
    private final double p99FrameTimeMs;
    private final int secondsSampled;
    private final long frameSamples;
    private final List<Integer> perSecondFps;
    private final Set<String> enabledMods;

    private ProbeReport(Map<String, Object> root) {
        this.runId = Json.asString(root.get("runId"), "");
        this.status = Json.asString(root.get("status"), "MISSING");
        this.message = Json.asString(root.get("message"), "");
        this.phase = Json.asString(root.get("phase"), "");
        this.minecraftVersion = Json.asString(root.get("minecraftVersion"), "");

        Map<String, Object> measurement = Json.asObject(root.get("measurement"));
        this.averageFps = number(measurement.get("averageFps"));
        this.medianFps = number(measurement.get("medianFps"));
        this.minFps = number(measurement.get("minFps"));
        this.maxFps = number(measurement.get("maxFps"));
        this.stdDevFps = number(measurement.get("stdDevFps"));
        this.onePercentLowFps = number(measurement.get("onePercentLowFps"));
        this.pointOnePercentLowFps = number(measurement.get("pointOnePercentLowFps"));
        this.p99FrameTimeMs = number(measurement.get("p99FrameTimeMs"));
        this.secondsSampled = (int) Json.asLong(measurement.get("secondsSampled"), 0);
        this.frameSamples = Json.asLong(measurement.get("frameSamples"), 0);

        List<Integer> series = new ArrayList<>();
        for (Object value : Json.asArray(root.get("perSecondFps"))) {
            series.add((int) Json.asLong(value, 0));
        }
        this.perSecondFps = List.copyOf(series);

        Set<String> mods = new TreeSet<>();
        for (Object value : Json.asArray(root.get("enabledMods"))) {
            String id = Json.asString(value, null);
            if (id != null) {
                mods.add(id);
            }
        }
        this.enabledMods = Set.copyOf(mods);
    }

    public static ProbeReport parse(String json) {
        return new ProbeReport(Json.parseObject(json));
    }

    private static double number(Object value) {
        return value instanceof Double d ? d : Double.NaN;
    }

    public String runId() {
        return runId;
    }

    public String status() {
        return status;
    }

    public String message() {
        return message;
    }

    public String phase() {
        return phase;
    }

    public String minecraftVersion() {
        return minecraftVersion;
    }

    public boolean isUsable() {
        return STATUS_OK.equals(status) && Double.isFinite(averageFps) && averageFps > 0 && secondsSampled > 0;
    }

    public double averageFps() {
        return averageFps;
    }

    public double medianFps() {
        return medianFps;
    }

    public double minFps() {
        return minFps;
    }

    public double maxFps() {
        return maxFps;
    }

    public double stdDevFps() {
        return stdDevFps;
    }

    public double onePercentLowFps() {
        return onePercentLowFps;
    }

    public double pointOnePercentLowFps() {
        return pointOnePercentLowFps;
    }

    public double p99FrameTimeMs() {
        return p99FrameTimeMs;
    }

    public int secondsSampled() {
        return secondsSampled;
    }

    public long frameSamples() {
        return frameSamples;
    }

    public List<Integer> perSecondFps() {
        return perSecondFps;
    }

    public Set<String> enabledMods() {
        return enabledMods;
    }

    public String summary() {
        if (!isUsable()) {
            return status + (message.isBlank() ? "" : " (" + message + ")");
        }
        return String.format(Locale.ROOT, "%.1f FPS avg, %.1f 1%% low, %d s sampled",
                averageFps, onePercentLowFps, secondsSampled);
    }
}
