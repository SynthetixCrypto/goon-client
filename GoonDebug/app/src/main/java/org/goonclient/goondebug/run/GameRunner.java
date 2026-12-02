package org.goonclient.goondebug.run;

import org.goonclient.goondebug.prism.PrismInstallation;
import org.goonclient.goondebug.prism.PrismInstance;
import org.goonclient.goondebug.util.Cancellation;
import org.goonclient.goondebug.util.Log;
import org.goonclient.goondebug.util.Progress;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class GameRunner {

    private static final long HEARTBEAT_SECONDS = 60;

    private static final int SHUTDOWN_GRACE_SECONDS = 25;

    private static final int WORLD_SAVE_GRACE_SECONDS = 90;

    private static final long CLEAN_EXIT_SECONDS = 150;

    private final PrismInstallation prism;
    private final PrismInstance instance;
    private final Progress progress;
    private final Cancellation cancellation;

    public GameRunner(PrismInstallation prism, PrismInstance instance) {
        this(prism, instance, Progress.NONE, Cancellation.NONE);
    }

    public GameRunner(PrismInstallation prism, PrismInstance instance,
                      Progress progress, Cancellation cancellation) {
        this.prism = prism;
        this.instance = instance;
        this.progress = progress;
        this.cancellation = cancellation;
    }

    public record Attempt(ProbeReport report, String failure, Duration elapsed) {
        public boolean succeeded() {
            return report != null && report.isUsable();
        }
    }

    public Attempt run(String runId, RunSettings settings) throws IOException {
        Path reportPath = instance.probeDir().resolve("report.json");
        Files.createDirectories(instance.probeDir());
        Files.deleteIfExists(reportPath);

        writeProbeConfig(runId, settings, reportPath);
        instance.writeBenchmarkOptions(settings.renderDistance(), settings.simulationDistance());

        List<String> command = buildCommand(settings);
        Log.debug("launching: " + String.join(" ", command));

        Path launchLog = instance.probeDir().resolve("launch-" + runId + ".log");
        long start = System.nanoTime();

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(instance.root().toFile());
        builder.redirectErrorStream(true);

        Process process;
        try {
            process = builder.start();
        } catch (IOException e) {
            throw new IOException("""
                    Could not start Prism Launcher: %s

                    GoonDebug tried to run %s. Point --prism-exe at the Prism Launcher
                    program file itself (%s), not at the folder it lives in."""
                    .formatted(e.getMessage(), prism.executable(), PrismInstallation.binaryName()), e);
        }
        Thread output = pumpOutput(process, launchLog, runId);
        try {
            String failure = waitForReport(process, reportPath, settings);
            Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

            if (failure != null) {
                return new Attempt(null, failure, elapsed);
            }
            ProbeReport report = ProbeReport.parse(Files.readString(reportPath, StandardCharsets.UTF_8));

            if (!runId.equals(report.runId())) {
                return new Attempt(null, """
                        the game did not read the settings GoonDebug wrote for this run \
                        (it reported run '%s' instead of '%s'). The settings are written to \
                        %s; check that the probe mod is reading from the same folder."""
                        .formatted(report.runId(), runId,
                                instance.probeDir().toAbsolutePath()), elapsed);
            }

            if (!report.isUsable()) {
                return new Attempt(report, "the probe reported " + report.status()
                        + (report.message().isBlank() ? "" : ": " + report.message()), elapsed);
            }
            return new Attempt(report, null, elapsed);
        } finally {
            if (settings.createWorld()) {
                awaitCleanExit(process);
            }
            terminate(process);
            join(output);
        }
    }

    private static Thread pumpOutput(Process process, Path launchLog, String runId) {
        Thread thread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
                 Writer writer = Files.newBufferedWriter(launchLog, StandardCharsets.UTF_8,
                         StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    writer.write(line);
                    writer.write(System.lineSeparator());
                    writer.flush();
                    Log.game(runId, line);
                }
            } catch (IOException e) {
                Log.warn("lost the game's output for run " + runId + ": " + e.getMessage());
            }
        }, "goondebug-game-output-" + runId);
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private static void join(Thread thread) {
        try {
            thread.join(10_000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String waitForReport(Process process, Path reportPath, RunSettings settings)
            throws Cancellation.Cancelled {
        long startedAt = System.nanoTime();
        long budget = settings.launchTimeoutSeconds();
        long deadline = startedAt + budget * 1_000_000_000L;
        long graceAfterExit = 20_000_000_000L;
        long exitedAt = -1L;
        long nextHeartbeat = HEARTBEAT_SECONDS;

        while (System.nanoTime() < deadline) {
            cancellation.check();

            if (Files.isRegularFile(reportPath)) {
                sleep(250);
                progress.currentRun(-1, -1);
                return null;
            }
            if (!process.isAlive()) {
                if (exitedAt < 0) {
                    exitedAt = System.nanoTime();
                } else if (System.nanoTime() - exitedAt > graceAfterExit) {
                    progress.currentRun(-1, -1);
                    return "the game exited without producing a measurement (exit code "
                            + process.exitValue() + ")";
                }
            }

            long elapsed = (System.nanoTime() - startedAt) / 1_000_000_000L;
            progress.currentRun(elapsed, budget);
            if (elapsed >= nextHeartbeat) {
                nextHeartbeat += HEARTBEAT_SECONDS;
                Log.info("  " + stage(elapsed, settings) + " (" + clock(elapsed)
                        + " of up to " + clock(budget) + ")");
            }
            sleep(1000);
        }
        progress.currentRun(-1, -1);
        return "timed out after " + settings.launchTimeoutSeconds() + "s waiting for a measurement";
    }

    private static String stage(long elapsed, RunSettings settings) {
        long loaded = settings.worldTimeoutSeconds();
        if (elapsed < 60) {
            return "starting Minecraft";
        }
        if (settings.createWorld() && elapsed < loaded) {
            return "generating the benchmark world";
        }
        if (elapsed < loaded) {
            return "loading the world, then warming up for " + settings.warmupSeconds() + "s";
        }
        if (elapsed < loaded + settings.warmupSeconds() + settings.measureSeconds()) {
            return "measuring";
        }
        return "finishing the run";
    }

    private static String clock(long seconds) {
        return seconds < 60 ? seconds + "s" : (seconds / 60) + "m" + String.format("%02d", seconds % 60) + "s";
    }

    private List<String> buildCommand(RunSettings settings) {
        List<String> command = new ArrayList<>();
        command.add(prism.executable().toString());
        command.add("--launch");
        command.add(instance.id());
        command.add("--offline");
        command.add(settings.playerName());

        if (settings.createWorld()) {
            return command;
        }
        if (settings.serverAddress() != null && !settings.serverAddress().isBlank()) {
            command.add("--server");
            command.add(settings.serverAddress());
        } else if (settings.worldName() != null && !settings.worldName().isBlank()) {
            command.add("--world");
            command.add(settings.worldName());
        }
        return command;
    }

    private void writeProbeConfig(String runId, RunSettings settings, Path reportPath) throws IOException {
        String properties = String.format(Locale.ROOT, """
                # Written by GoonDebug before each run.
                runId=%s
                warmupSeconds=%d
                measureSeconds=%d
                worldTimeoutSeconds=%d
                worldSettleSeconds=5
                createWorld=%b
                worldName=%s
                worldSeed=%d
                freezeWorld=%b
                shutdownGraceSeconds=%d
                reportPath=%s
                exitWhenDone=true
                """,
                runId,
                settings.warmupSeconds(),
                settings.measureSeconds(),
                settings.worldTimeoutSeconds(),
                settings.createWorld(),
                settings.worldName() == null ? "" : settings.worldName(),
                settings.worldSeed(),
                settings.serverAddress() == null || settings.serverAddress().isBlank(),
                settings.createWorld() ? WORLD_SAVE_GRACE_SECONDS : SHUTDOWN_GRACE_SECONDS,
                reportPath.toAbsolutePath());
        Files.writeString(instance.probeDir().resolve("probe.properties"), properties, StandardCharsets.UTF_8);
    }

    private void awaitCleanExit(Process process) {
        Log.info("  waiting for the game to save and close");
        long deadline = System.nanoTime() + CLEAN_EXIT_SECONDS * 1_000_000_000L;
        while (System.nanoTime() < deadline) {
            boolean alive = process.isAlive() || process.descendants().findAny().isPresent();
            if (!alive) {
                return;
            }
            sleep(1000);
        }
        Log.warn("  the game did not close on its own; it will be stopped");
    }

    private void terminate(Process process) {
        if (!process.isAlive()) {
            return;
        }
        Log.debug("shutting down the launcher process tree");
        process.descendants().forEach(ProcessHandle::destroy);
        process.destroy();
        try {
            if (!process.waitFor(20, java.util.concurrent.TimeUnit.SECONDS)) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
                process.waitFor(10, java.util.concurrent.TimeUnit.SECONDS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
