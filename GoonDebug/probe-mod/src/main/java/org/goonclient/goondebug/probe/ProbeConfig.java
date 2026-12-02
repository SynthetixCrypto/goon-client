package org.goonclient.goondebug.probe;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

final class ProbeConfig {

    private static final String DEFAULT_PATH = ProbeMod.DIRECTORY + "/probe.properties";

    final String runId;
    final int warmupSeconds;
    final int measureSeconds;
    final int worldTimeoutSeconds;
    final int worldSettleSeconds;
    final int frameTimePollMicros;
    final Path reportPath;
    final boolean exitWhenDone;
    final boolean createWorld;
    final String worldName;
    final long worldSeed;
    final boolean freezeWorld;
    final int shutdownGraceSeconds;

    private ProbeConfig(Properties p, Path base) {
        this.runId = p.getProperty("runId", "unknown");
        this.warmupSeconds = intOf(p, "warmupSeconds", 20);
        this.measureSeconds = intOf(p, "measureSeconds", 60);
        this.worldTimeoutSeconds = intOf(p, "worldTimeoutSeconds", 300);
        this.worldSettleSeconds = intOf(p, "worldSettleSeconds", 5);
        this.frameTimePollMicros = Math.max(50, intOf(p, "frameTimePollMicros", 500));
        this.exitWhenDone = Boolean.parseBoolean(p.getProperty("exitWhenDone", "true"));
        this.createWorld = Boolean.parseBoolean(p.getProperty("createWorld", "false"));
        this.worldName = p.getProperty("worldName", "goondebug");
        this.worldSeed = longOf(p, "worldSeed", 3000L);
        this.freezeWorld = Boolean.parseBoolean(p.getProperty("freezeWorld", "true"));
        this.shutdownGraceSeconds = intOf(p, "shutdownGraceSeconds", 25);

        String report = p.getProperty("reportPath", ProbeMod.DIRECTORY + "/report.json");
        Path candidate = Paths.get(report);
        this.reportPath = candidate.isAbsolute() ? candidate : base.resolve(candidate);
    }

    static ProbeConfig load() {
        Path base = Paths.get("").toAbsolutePath();
        String override = System.getProperty("goondebug.probe.config");
        Path path = override != null ? Paths.get(override) : base.resolve(DEFAULT_PATH);

        Properties props = new Properties();
        if (Files.isReadable(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            } catch (IOException e) {
                ProbeMod.LOG.warn("[goondebug] could not read {}: {}", path, e.toString());
            }
        }
        return new ProbeConfig(props, base);
    }

    private static long longOf(Properties p, String key, long fallback) {
        String raw = p.getProperty(key);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int intOf(Properties p, String key, int fallback) {
        return (int) longOf(p, key, fallback);
    }
}
