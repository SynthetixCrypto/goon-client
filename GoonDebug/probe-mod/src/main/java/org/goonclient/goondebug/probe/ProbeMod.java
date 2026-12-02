package org.goonclient.goondebug.probe;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;

public final class ProbeMod implements ClientModInitializer {

    static final Logger LOG = LoggerFactory.getLogger("goondebug");

    public static final String DIRECTORY = "goondebug";

    private final AtomicBoolean reportWritten = new AtomicBoolean(false);
    private final Report report = new Report();
    private ProbeConfig config;

    @Override
    public void onInitializeClient() {
        config = ProbeConfig.load();
        report.runId = config.runId;

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (!reportWritten.get()) {
                report.status = Report.STATUS_INCOMPLETE;
                report.message = "the game exited during phase " + report.phase;
                flushReport();
            }
        }, "goondebug-probe-shutdown"));

        Thread worker = new Thread(this::run, "goondebug-probe-measure");
        worker.setDaemon(true);
        worker.setPriority(Thread.MIN_PRIORITY);
        worker.start();

        LOG.info("[goondebug] armed: run={} warmup={}s measure={}s report={}",
                config.runId, config.warmupSeconds, config.measureSeconds, config.reportPath);
    }

    private void run() {
        try {
            describeEnvironment();

            report.phase = "AWAIT_CLIENT";
            Minecraft client = awaitClient();
            if (client == null) {
                fail("the Minecraft client never finished starting");
                return;
            }

            if (config.createWorld) {
                report.phase = "CREATE_WORLD";
                if (!createWorld(client)) {
                    return;
                }
            }

            report.phase = "AWAIT_WORLD";
            if (!awaitWorld(client)) {
                report.status = Report.STATUS_TIMEOUT_NO_WORLD;
                report.message = "no world was entered within " + config.worldTimeoutSeconds + "s";
                finish(client);
                return;
            }

            if (config.freezeWorld) {
                WorldMaker.Frozen frozen = WorldMaker.freeze(client);
                LOG.info("[goondebug] froze the world: {} settings applied via {}",
                        frozen.applied(), frozen.how());
                if (frozen.applied() == 0) {
                    report.message = "the world could not be frozen; runs may vary more than usual";
                }
            }

            report.phase = "WARMUP";
            LOG.info("[goondebug] in world; warming up for {}s", config.warmupSeconds);
            if (!idle(client, seconds(config.warmupSeconds))) {
                worldLost();
                finish(client);
                return;
            }

            report.phase = "MEASURE";
            LOG.info("[goondebug] measuring for {}s", config.measureSeconds);
            Measurement measurement = new Measurement();
            boolean complete = measure(client, measurement);

            report.result = measurement.reduce();
            report.perSecondFps = measurement.perSecondSeries();

            if (!complete) {
                worldLost();
            } else if (!measurement.hasFpsSamples()) {
                fail("no FPS samples were captured");
                finish(client);
                return;
            } else {
                report.status = Report.STATUS_OK;
                report.message = "";
                LOG.info("[goondebug] average {} FPS over {}s (1% low {})",
                        String.format("%.1f", report.result.averageFps),
                        report.result.secondsSampled,
                        String.format("%.1f", report.result.onePercentLowFps));
            }

            finish(client);
        } catch (Throwable t) {
            LOG.error("[goondebug] probe failed", t);
            fail("probe threw " + t);
        }
    }

    private Minecraft awaitClient() {
        long deadline = System.nanoTime() + seconds(config.worldTimeoutSeconds);
        while (System.nanoTime() < deadline) {
            Minecraft client = Minecraft.getInstance();
            if (client != null) {
                return client;
            }
            sleep(100);
        }
        return null;
    }

    private boolean createWorld(Minecraft client) {
        long deadline = System.nanoTime() + seconds(config.worldTimeoutSeconds);
        while (!client.isGameLoadFinished() && System.nanoTime() < deadline) {
            sleep(500);
        }
        LOG.info("[goondebug] the client is ready; asking it for world '{}'", config.worldName);
        sleep(2000);

        String lastRefusal = null;
        for (int attempt = 1; System.nanoTime() < deadline; attempt++) {
            try {
                WorldMaker.create(client, config.worldName, config.worldSeed);
                return true;
            } catch (WorldMaker.Refused e) {
                lastRefusal = e.getMessage();
                LOG.warn("[goondebug] attempt {} to create the world was refused: {}",
                        attempt, e.getMessage());
                sleep(5000);
            }
        }
        fail("the game kept refusing to create a world"
                + (lastRefusal == null ? "" : ": " + lastRefusal));
        return false;
    }

    private boolean awaitWorld(Minecraft client) {
        long deadline = System.nanoTime() + seconds(config.worldTimeoutSeconds);
        long settleFor = seconds(config.worldSettleSeconds);
        long stableSince = -1L;

        while (System.nanoTime() < deadline) {
            if (isInWorld(client)) {
                if (stableSince < 0) {
                    stableSince = System.nanoTime();
                } else if (System.nanoTime() - stableSince >= settleFor) {
                    return true;
                }
            } else {
                stableSince = -1L;
            }
            sleep(200);
        }
        return false;
    }

    private boolean idle(Minecraft client, long durationNanos) {
        long end = System.nanoTime() + durationNanos;
        while (System.nanoTime() < end) {
            if (!isInWorld(client)) {
                return false;
            }
            sleep(200);
        }
        return true;
    }

    private boolean measure(Minecraft client, Measurement measurement) {
        long pollNanos = config.frameTimePollMicros * 1_000L;
        long start = System.nanoTime();
        long end = start + seconds(config.measureSeconds);
        long nextFpsSample = start + seconds(1);
        long lastFrameTime = -1L;

        while (System.nanoTime() < end) {
            long frameTime = client.getFrameTimeNs();
            if (frameTime > 0 && frameTime != lastFrameTime) {
                measurement.addFrameTime(frameTime);
                lastFrameTime = frameTime;
            }

            long now = System.nanoTime();
            if (now >= nextFpsSample) {
                if (!isInWorld(client)) {
                    return false;
                }
                measurement.addFpsSample(client.getFps());
                nextFpsSample += seconds(1);
            }

            LockSupport.parkNanos(pollNanos);
        }
        return isInWorld(client);
    }

    private static boolean isInWorld(Minecraft client) {
        return client.level != null && client.player != null;
    }

    private void describeEnvironment() {
        try {
            readLoaderMetadata();
        } catch (Throwable t) {
            LOG.warn("[goondebug] could not read mod metadata: {}", t.toString());
        }
    }

    private void readLoaderMetadata() {
        FabricLoader loader = FabricLoader.getInstance();
        report.minecraftVersion = loader.getModContainer("minecraft")
                .map(c -> c.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        report.loaderVersion = loader.getModContainer("fabricloader")
                .map(c -> c.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");

        List<String> ids = new ArrayList<>();
        for (ModContainer container : loader.getAllMods()) {
            ids.add(container.getMetadata().getId());
        }
        ids.sort(String::compareTo);
        report.enabledMods = ids;
    }

    private void worldLost() {
        report.status = Report.STATUS_WORLD_LOST;
        report.message = "the world was left before the measurement window finished";
    }

    private void fail(String message) {
        report.status = Report.STATUS_PROBE_ERROR;
        report.message = message;
        flushReport();
    }

    private void finish(Minecraft client) {
        flushReport();

        if (!config.exitWhenDone) {
            return;
        }

        LOG.info("[goondebug] measurement complete, shutting the game down");
        client.stop();
        long deadline = System.nanoTime() + seconds(config.shutdownGraceSeconds);
        while (System.nanoTime() < deadline) {
            sleep(250);
        }
        LOG.info("[goondebug] halting the JVM");
        Runtime.getRuntime().halt(0);
    }

    private void flushReport() {
        if (!reportWritten.compareAndSet(false, true)) {
            return;
        }
        try {
            report.writeTo(config.reportPath);
            LOG.info("[goondebug] wrote {} ({})", config.reportPath, report.status);
        } catch (IOException e) {
            LOG.error("[goondebug] could not write the report to {}", config.reportPath, e);
        }
    }

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static long seconds(long count) {
        return count * 1_000_000_000L;
    }
}
