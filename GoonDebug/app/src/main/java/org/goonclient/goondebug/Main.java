package org.goonclient.goondebug;

import org.goonclient.goondebug.gui.Gui;
import org.goonclient.goondebug.update.UpdateCheck;
import org.goonclient.goondebug.util.Cancellation;
import org.goonclient.goondebug.util.Log;
import org.goonclient.goondebug.util.Progress;

import java.io.IOException;

public final class Main {

    private static volatile boolean stoppingViaSignal;

    private static volatile boolean searching;

    public static void main(String[] args) {
        Config config;
        try {
            config = Config.parse(args);
        } catch (Config.BadOption e) {
            System.err.println(e.getMessage());
            System.err.println();
            System.err.println("Run with --help to see every option.");
            System.exit(2);
            return;
        } catch (RuntimeException e) {
            System.err.println("Bad arguments: " + e.getMessage());
            System.err.println();
            System.err.println(Config.usage());
            System.exit(2);
            return;
        }

        if (config.help) {
            System.out.println(Config.usage());
            return;
        }
        if (config.version) {
            System.out.println("GoonDebug " + Config.VERSION);
            if (config.checkForUpdates) {
                UpdateCheck.check(Config.VERSION).ifPresent(update ->
                        System.out.println("A newer release is out: " + update.version()
                                + " - " + update.url()));
            }
            return;
        }

        if (useWindow(args, config)) {
            config.useHomeForReports();
            Log.toFile(config.reportDir.resolve("goondebug.log"));
            Gui.launch(config);
            return;
        }

        runInTerminal(config);
    }

    private static boolean useWindow(String[] args, Config config) {
        if (config.noGui) {
            return false;
        }
        if (config.gui) {
            if (!Gui.available()) {
                System.err.println("--gui was asked for, but this machine has no display."
                        + " Running in the terminal instead.");
                return false;
            }
            return true;
        }
        return args.length == 0 && Gui.available();
    }

    private static void runInTerminal(Config config) {
        Log.toFile(config.reportDir.resolve("goondebug.log"));

        Log.raw("""
                GoonDebug
                Finds the mod that is costing you frames.
                """);

        announceUpdates(config);

        Cancellation cancellation = new Cancellation();
        installStopHandler(cancellation);

        try {
            searching = true;
            int exitCode = new Debugger(config, Progress.NONE, cancellation).run();
            searching = false;
            finish(exitCode);
        } catch (IOException e) {
            searching = false;
            Log.blank();
            Log.exception(e.getMessage() == null ? e.toString() : e.getMessage(), e);
            finish(1);
        } catch (RuntimeException e) {
            searching = false;
            Log.blank();
            Log.exception("Unexpected failure: " + e, e);
            finish(1);
        } finally {
            searching = false;
            Log.close();
        }
    }

    private static void announceUpdates(Config config) {
        if (!config.checkForUpdates) {
            return;
        }
        UpdateCheck.checkInBackground(Config.VERSION, update -> {
            Log.blank();
            Log.info("GoonDebug " + update.version() + " is out; this is " + Config.VERSION + ".");
            Log.info("Get it from " + update.url());
            Log.blank();
        });
    }

    private static void installStopHandler(Cancellation cancellation) {
        Thread searchThread = Thread.currentThread();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (!searching) {
                return;
            }
            stoppingViaSignal = true;
            cancellation.cancel();
            System.out.println();
            System.out.println("Stopping. Putting every mod back where it was, one moment...");
            try {
                searchThread.join(120_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "goondebug-stop"));
    }

    private static void finish(int exitCode) {
        Log.close();
        if (!stoppingViaSignal) {
            System.exit(exitCode);
        }
    }
}
