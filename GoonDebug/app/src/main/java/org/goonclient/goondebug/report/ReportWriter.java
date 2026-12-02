package org.goonclient.goondebug.report;

import org.goonclient.goondebug.Config;
import org.goonclient.goondebug.prism.PrismInstance;
import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ReportWriter {

    private static final DateTimeFormatter STAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter FILE_STAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneId.systemDefault());

    public static Path write(Findings findings, Config config, PrismInstance instance, Path reportDir)
            throws IOException {
        Files.createDirectories(reportDir);
        String stamp = FILE_STAMP.format(findings.finishedAt != null
                ? findings.finishedAt : java.time.Instant.now());

        Path textPath = reportDir.resolve("fps-report-" + stamp + ".txt");
        Path jsonPath = reportDir.resolve("fps-report-" + stamp + ".json");

        String text = renderText(findings, config, instance);
        Files.writeString(textPath, text, StandardCharsets.UTF_8);
        Files.writeString(jsonPath, renderJson(findings), StandardCharsets.UTF_8);

        Log.blank();
        Log.raw(text);
        Log.info("report written to " + textPath.toAbsolutePath());
        return textPath;
    }

    private static String renderText(Findings f, Config config, PrismInstance instance) {
        StringBuilder sb = new StringBuilder();
        sb.append("GoonDebug report\n");
        sb.append("======================\n\n");

        sb.append(headline(f)).append("\n\n");

        if (!f.culprits.isEmpty()) {
            sb.append("Mods responsible\n");
            sb.append("----------------\n");
            for (Findings.Culprit culprit : f.culprits) {
                sb.append(String.format(Locale.ROOT, "  %-28s %s  [%s bundle]%n",
                        culprit.modId(), culprit.name(), culprit.bundle()));
                sb.append(culprit.aloneReproduces()
                        ? "    Costs frames on its own, with only the performance mods alongside it.\n"
                        : "    Measured fine on its own; it costs frames alongside the rest of the pack.\n");
            }
            sb.append("\n  Try removing ").append(f.culprits.size() == 1
                    ? "this mod" : "these mods").append(" from your own installation and see if it helps.\n\n");
        }

        sb.append("Measurements\n");
        sb.append("------------\n");
        if (Double.isFinite(f.vanillaFps)) {
            sb.append(row("Unmodded Minecraft", f.vanillaFps));
        }
        sb.append(row("Performance mods only", f.baselineFps));
        sb.append(row("Full modpack", f.fullPackFps));
        sb.append(String.format(Locale.ROOT, "  %-26s %s%n", "Run-to-run noise",
                String.format(Locale.ROOT, "+/- %.1f FPS", f.noiseFps)));
        sb.append(String.format(Locale.ROOT, "  %-26s %s%n", "Degraded below",
                String.format(Locale.ROOT, "%.1f FPS", f.threshold)));

        sb.append('\n');
        sb.append(samples("Unmodded runs", f.vanillaSamples));
        sb.append(samples("Performance-only runs", f.baselineSamples));
        sb.append(samples("Full modpack runs", f.fullPackSamples));
        if (f.worstInstability > 0.25) {
            sb.append(String.format(Locale.ROOT,
                    "%n  Identical runs disagreed by up to %.0f%%. Figures above are medians.%n",
                    100 * f.worstInstability));
        }
        if (Double.isFinite(f.performanceModsCost)) {
            sb.append(String.format(Locale.ROOT,
                    "%n  Note: the performance mods themselves cost %.1f FPS against unmodded%n"
                            + "  Minecraft. They are the baseline every run is compared against, so%n"
                            + "  they were never candidates and cannot be blamed here.%n",
                    f.performanceModsCost));
        }
        sb.append('\n');

        sb.append("How this was measured\n");
        sb.append("---------------------\n");
        sb.append("  Minecraft ").append(f.minecraftVersion)
                .append(" / Fabric ").append(f.loaderVersion).append('\n');
        sb.append("  Bundles: ").append(String.join(", ", f.bundles)).append('\n');
        sb.append("  ").append(f.totalMods).append(" mods installed, ")
                .append(f.searchedMods.size()).append(" searched, ")
                .append(f.pinnedMods.size()).append(" pinned on throughout (performance mods, ")
                .append(f.hiddenMods.size()).append(" hidden mods, dependencies and the probe)\n");
        sb.append("  Settings: ").append(f.settingsSource.isBlank()
                ? "defaults; no GoonClient installation was found"
                : "copied from " + f.settingsSource).append('\n');
        sb.append("  ").append(config.measureSeconds).append("s measured per run after a ")
                .append(config.warmupSeconds).append("s warmup, at ")
                .append(config.windowWidth).append('x').append(config.windowHeight)
                .append(", render distance ").append(config.renderDistance).append('\n');
        if (!f.excluded.isEmpty()) {
            sb.append("  Deliberately left out: ").append(String.join(", ", f.excluded)).append('\n');
        }
        sb.append("  ").append(f.totalRuns).append(" runs in total");
        if (f.startedAt != null && f.finishedAt != null) {
            sb.append(", over ").append(human(Duration.between(f.startedAt, f.finishedAt)));
        }
        sb.append("\n  Instance: ").append(instance == null ? "n/a" : instance.root()).append('\n');
        sb.append('\n');

        if (!f.tests.isEmpty()) {
            sb.append("Search log\n");
            sb.append("----------\n");
            sb.append(String.format(Locale.ROOT, "  %-6s %-16s %6s %10s  %s%n",
                    "round", "step", "mods", "avg FPS", "verdict"));
            for (Findings.TestRecord test : f.tests) {
                sb.append(String.format(Locale.ROOT, "  %-6d %-16s %6d %10s  %s%n",
                        test.round(), test.kind().toLowerCase(Locale.ROOT), test.modsEnabled(),
                        Double.isFinite(test.averageFps())
                                ? String.format(Locale.ROOT, "%.1f", test.averageFps()) : "-",
                        test.outcome()));
            }
            sb.append('\n');
        }

        sb.append("Generated ").append(STAMP.format(
                f.finishedAt != null ? f.finishedAt : java.time.Instant.now())).append('\n');
        return sb.toString();
    }

    public static String shortHeadline(Findings f) {
        if (f.conclusion == null) {
            return "The search did not finish.";
        }
        return switch (f.conclusion) {
            case FOUND -> f.culprits.size() == 1
                    ? f.culprits.get(0).name() + " is costing you frames."
                    : f.culprits.size() + " mods together are costing you frames.";
            case NO_REGRESSION -> "No single mod is responsible.";
            case DIFFUSE -> "The cost is spread across many mods, not one.";
            case UNSTABLE -> "Inconclusive: the measurements were not repeatable.";
            case HALTED -> "Inconclusive: runs kept failing to measure.";
        };
    }

    public static String headline(Findings f) {
        if (f.conclusion == null) {
            return "The search did not finish.";
        }
        return switch (f.conclusion) {
            case FOUND -> f.culprits.size() == 1
                    ? "Result: " + f.culprits.get(0).name() + " is costing you frames."
                    : "Result: " + f.culprits.size() + " mods together are costing you frames.";
            case NO_REGRESSION -> """
                    Result: no single mod is responsible.

                    Removing everything except the performance mods did not measurably improve the
                    frame rate, so the pack is not hiding one bad mod. If the game still feels slow,
                    the limit is more likely your hardware, your graphics settings or your driver.""";
            case DIFFUSE -> """
                    Result: no single mod is responsible.

                    The frame rate really is lower with the full pack, but no individual mod or small
                    group reproduced the loss on its own. The cost is spread across many mods, so
                    removing any one of them will not give the frames back.""";
            case UNSTABLE -> """
                    Result: inconclusive - the measurements were not repeatable.

                    Identical runs of the same mods disagreed by too much for any comparison
                    between them to mean anything, so no mod has been blamed. This points at
                    something outside the modpack disturbing the frame rate: another program
                    competing for the GPU, the game window being covered or minimised, or the
                    machine thermal throttling. The individual readings are listed below.""";
            case HALTED -> """
                    Result: inconclusive.

                    The search stopped because runs kept failing to produce a measurement on both
                    sides of a split, which usually means more than one mod is breaking the run in
                    its own way. The search log below shows where it gave up.""";
        };
    }

    private static String samples(String label, java.util.List<Double> values) {
        if (values.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(String.format(Locale.ROOT, "%.0f", values.get(i)));
        }
        return String.format(Locale.ROOT, "  %-26s %s%n", label, sb);
    }

    private static String row(String label, double fps) {
        return String.format(Locale.ROOT, "  %-26s %s%n", label,
                Double.isFinite(fps) ? String.format(Locale.ROOT, "%.1f FPS", fps) : "not measured");
    }

    private static String renderJson(Findings f) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"schema\": 1,\n");
        sb.append("  \"conclusion\": \"").append(f.conclusion).append("\",\n");
        sb.append("  \"minecraftVersion\": \"").append(escape(f.minecraftVersion)).append("\",\n");
        sb.append("  \"loaderVersion\": \"").append(escape(f.loaderVersion)).append("\",\n");
        sb.append("  \"vanillaFps\": ").append(num(f.vanillaFps)).append(",\n");
        sb.append("  \"baselineFps\": ").append(num(f.baselineFps)).append(",\n");
        sb.append("  \"fullPackFps\": ").append(num(f.fullPackFps)).append(",\n");
        sb.append("  \"threshold\": ").append(num(f.threshold)).append(",\n");
        sb.append("  \"noiseFps\": ").append(num(f.noiseFps)).append(",\n");
        sb.append("  \"totalMods\": ").append(f.totalMods).append(",\n");
        sb.append("  \"totalRuns\": ").append(f.totalRuns).append(",\n");

        sb.append("  \"culprits\": [\n");
        for (int i = 0; i < f.culprits.size(); i++) {
            Findings.Culprit c = f.culprits.get(i);
            sb.append("    {\"modId\": \"").append(escape(c.modId()))
                    .append("\", \"name\": \"").append(escape(c.name()))
                    .append("\", \"bundle\": \"").append(escape(c.bundle()))
                    .append("\", \"round\": ").append(c.round())
                    .append(", \"aloneReproduces\": ").append(c.aloneReproduces()).append('}');
            sb.append(i < f.culprits.size() - 1 ? ",\n" : "\n");
        }
        sb.append("  ],\n");

        sb.append("  \"tests\": [\n");
        for (int i = 0; i < f.tests.size(); i++) {
            Findings.TestRecord t = f.tests.get(i);
            sb.append("    {\"round\": ").append(t.round())
                    .append(", \"kind\": \"").append(escape(t.kind()))
                    .append("\", \"modsEnabled\": ").append(t.modsEnabled())
                    .append(", \"averageFps\": ").append(num(t.averageFps()))
                    .append(", \"outcome\": \"").append(escape(t.outcome())).append("\"}");
            sb.append(i < f.tests.size() - 1 ? ",\n" : "\n");
        }
        sb.append("  ]\n");
        sb.append("}\n");
        return sb.toString();
    }

    private static String num(double value) {
        return Double.isFinite(value) ? String.format(Locale.ROOT, "%.2f", value) : "null";
    }

    private static String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String human(Duration duration) {
        long minutes = duration.toMinutes();
        return minutes < 60 ? minutes + " min" : minutes / 60 + " h " + minutes % 60 + " min";
    }
}
