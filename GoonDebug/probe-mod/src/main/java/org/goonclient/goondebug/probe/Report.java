package org.goonclient.goondebug.probe;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class Report {

    static final String STATUS_OK = "OK";
    static final String STATUS_TIMEOUT_NO_WORLD = "TIMEOUT_NO_WORLD";
    static final String STATUS_WORLD_LOST = "WORLD_LOST";
    static final String STATUS_PROBE_ERROR = "PROBE_ERROR";
    static final String STATUS_INCOMPLETE = "INCOMPLETE";

    String runId = "unknown";
    String status = STATUS_PROBE_ERROR;
    String message = "";
    String phase = "STARTING";
    String minecraftVersion = "";
    String loaderVersion = "";
    long startedEpochMs = System.currentTimeMillis();
    long finishedEpochMs;
    Measurement.Result result;
    List<Integer> perSecondFps = new ArrayList<>();
    List<String> enabledMods = new ArrayList<>();

    void writeTo(Path path) throws IOException {
        finishedEpochMs = System.currentTimeMillis();

        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        StringBuilder sb = new StringBuilder(4096);
        sb.append("{\n");
        field(sb, "schema", 1).append(",\n");
        field(sb, "runId", runId).append(",\n");
        field(sb, "status", status).append(",\n");
        field(sb, "message", message).append(",\n");
        field(sb, "phase", phase).append(",\n");
        field(sb, "minecraftVersion", minecraftVersion).append(",\n");
        field(sb, "loaderVersion", loaderVersion).append(",\n");
        field(sb, "startedEpochMs", startedEpochMs).append(",\n");
        field(sb, "finishedEpochMs", finishedEpochMs).append(",\n");

        sb.append("  \"measurement\": ");
        if (result == null) {
            sb.append("null");
        } else {
            sb.append("{\n");
            number(sb, "    ", "averageFps", result.averageFps).append(",\n");
            number(sb, "    ", "medianFps", result.medianFps).append(",\n");
            number(sb, "    ", "minFps", result.minFps).append(",\n");
            number(sb, "    ", "maxFps", result.maxFps).append(",\n");
            number(sb, "    ", "stdDevFps", result.stdDevFps).append(",\n");
            number(sb, "    ", "onePercentLowFps", result.onePercentLowFps).append(",\n");
            number(sb, "    ", "pointOnePercentLowFps", result.pointOnePercentLowFps).append(",\n");
            number(sb, "    ", "medianFrameTimeMs", result.medianFrameTimeMs).append(",\n");
            number(sb, "    ", "p99FrameTimeMs", result.p99FrameTimeMs).append(",\n");
            number(sb, "    ", "maxFrameTimeMs", result.maxFrameTimeMs).append(",\n");
            sb.append("    \"secondsSampled\": ").append(result.secondsSampled).append(",\n");
            sb.append("    \"frameSamples\": ").append(result.frameSamples).append('\n');
            sb.append("  }");
        }
        sb.append(",\n");

        sb.append("  \"perSecondFps\": [");
        for (int i = 0; i < perSecondFps.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(perSecondFps.get(i));
        }
        sb.append("],\n");

        sb.append("  \"enabledMods\": [");
        for (int i = 0; i < enabledMods.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append('"').append(escape(enabledMods.get(i))).append('"');
        }
        sb.append("]\n");
        sb.append("}\n");

        Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
        Files.writeString(tmp, sb.toString(), StandardCharsets.UTF_8);
        try {
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicUnsupported) {
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static StringBuilder field(StringBuilder sb, String key, String value) {
        return sb.append("  \"").append(key).append("\": \"").append(escape(value)).append('"');
    }

    private static StringBuilder field(StringBuilder sb, String key, long value) {
        return sb.append("  \"").append(key).append("\": ").append(value);
    }

    private static StringBuilder number(StringBuilder sb, String indent, String key, double value) {
        String rendered = Double.isFinite(value) ? String.format(Locale.ROOT, "%.3f", value) : "null";
        return sb.append(indent).append('"').append(key).append("\": ").append(rendered);
    }

    private static String escape(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(raw.length() + 8);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }
}
