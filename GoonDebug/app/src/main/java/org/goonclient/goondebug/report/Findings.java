package org.goonclient.goondebug.report;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Findings {

    public enum Conclusion {
        FOUND,
        NO_REGRESSION,
        DIFFUSE,
        HALTED,
        UNSTABLE
    }

    public record Culprit(String modId, String name, String bundle, int round,
                          boolean aloneReproduces) {
    }

    public record TestRecord(int round, String kind, int modsEnabled, double averageFps,
                             String outcome, String note) {
    }

    public Instant startedAt;
    public Instant finishedAt;

    public String minecraftVersion = "";
    public String loaderVersion = "";
    public List<String> bundles = new ArrayList<>();
    public List<String> excluded = new ArrayList<>();
    public String settingsSource = "";

    public int totalMods;
    public List<String> hiddenMods = new ArrayList<>();
    public List<String> pinnedMods = new ArrayList<>();
    public List<String> searchedMods = new ArrayList<>();
    public Map<String, String> modNames = new LinkedHashMap<>();

    public double vanillaFps = Double.NaN;
    public double baselineFps = Double.NaN;
    public double fullPackFps = Double.NaN;
    public double threshold = Double.NaN;
    public double deadBand = Double.NaN;
    public double noiseFps = Double.NaN;
    public double performanceModsCost = Double.NaN;

    public List<Double> vanillaSamples = new ArrayList<>();
    public List<Double> baselineSamples = new ArrayList<>();
    public List<Double> fullPackSamples = new ArrayList<>();
    public double worstInstability;
    public double withinRunSwing;

    public Conclusion conclusion;
    public List<Culprit> culprits = new ArrayList<>();
    public List<TestRecord> tests = new ArrayList<>();
    public int totalRuns;
    public int roundsRun;
}
