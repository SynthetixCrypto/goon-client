package org.goonclient.goondebug.gui;

import org.goonclient.goondebug.Config;
import org.goonclient.goondebug.Debugger;
import org.goonclient.goondebug.report.Findings;
import org.goonclient.goondebug.update.UpdateCheck;
import org.goonclient.goondebug.util.Cancellation;
import org.goonclient.goondebug.util.Log;
import org.goonclient.goondebug.util.Progress;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;

public final class MainWindow {

    private final Config config;
    private final JFrame frame = new JFrame("GoonDebug");
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private final SetupPanel setup;
    private final RunPanel run;
    private final ResultPanel result;

    private Consumer<String> logSink;

    private volatile Cancellation cancellation;
    private volatile Thread worker;

    public MainWindow(Config config) {
        this.config = config;
        this.setup = new SetupPanel(config, this::start);
        this.run = new RunPanel(this::requestStop);
        this.result = new ResultPanel(this::backToSetup, this::close);

        root.add(setup, "setup");
        root.add(run, "run");
        root.add(result, "result");

        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                close();
            }
        });
        frame.setContentPane(root);
        frame.setMinimumSize(new Dimension(720, 560));
        frame.setPreferredSize(new Dimension(880, 720));
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void show() {
        frame.setVisible(true);
        setup.refreshLater();
        if (config.checkForUpdates) {
            UpdateCheck.checkInBackground(Config.VERSION, update ->
                    SwingUtilities.invokeLater(() -> setup.showUpdate(update.version(), update.url())));
        }
    }


    private void start() {
        cards.show(root, "run");
        cancellation = new Cancellation();

        logSink = run::append;
        Log.addSink(logSink);
        Log.toFile(config.reportDir.resolve("goondebug.log"));

        Debugger debugger = new Debugger(config, new SwingProgress(run), cancellation);
        worker = new Thread(() -> execute(debugger), "goondebug-run");
        worker.setDaemon(false);
        worker.start();
    }

    private void execute(Debugger debugger) {
        try {
            int code = debugger.run();
            Findings findings = debugger.findings();
            SwingUtilities.invokeLater(() -> {
                run.finished();
                if (code == 130) {
                    result.showFailure("Stopped.",
                            "The search stopped after " + findings.totalRuns
                                    + " measured runs, before it could name a mod.",
                            logPath());
                } else if (findings.conclusion == null) {
                    result.showFailure("Finished without measuring.",
                            "No run produced a reading, so there is no verdict.", logPath());
                } else {
                    result.showResult(findings, debugger.reportPath());
                }
                cards.show(root, "result");
            });
        } catch (IOException e) {
            String message = e.getMessage() == null ? e.toString() : e.getMessage();
            Log.exception(message, e);
            SwingUtilities.invokeLater(() -> {
                run.finished();
                result.showFailure("It could not finish.", message, logPath());
                cards.show(root, "result");
            });
        } catch (RuntimeException e) {
            Log.exception("Unexpected failure: " + e, e);
            SwingUtilities.invokeLater(() -> {
                run.finished();
                result.showFailure("Something went wrong.", String.valueOf(e), logPath());
                cards.show(root, "result");
            });
        } finally {
            detachSink();
        }
    }

    private void requestStop() {
        Cancellation current = cancellation;
        if (current != null) {
            current.cancel();
            run.setPhase("Stopping");
            run.setDetail("Waiting for the run in flight to shut down, then putting every mod back.");
        }
    }

    private void backToSetup() {
        cards.show(root, "setup");
        setup.refresh();
    }

    private void close() {
        Thread current = worker;
        if (current != null && current.isAlive()) {
            int answer = JOptionPane.showConfirmDialog(frame,
                    "A search is still running. Stop it and close?\n"
                            + "Every mod will be put back where it was first.",
                    "GoonDebug", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            requestStop();
            frame.setVisible(false);
            new Thread(() -> {
                try {
                    current.join(60_000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                shutdown();
            }, "goondebug-shutdown").start();
            return;
        }
        shutdown();
    }

    private void shutdown() {
        detachSink();
        Log.close();
        frame.dispose();
        System.exit(0);
    }

    private void detachSink() {
        Consumer<String> sink = logSink;
        if (sink != null) {
            Log.removeSink(sink);
            logSink = null;
        }
    }

    private Path logPath() {
        return config.reportDir.resolve("goondebug.log").toAbsolutePath();
    }

    private record SwingProgress(RunPanel panel) implements Progress {

        @Override
        public void phase(String name) {
            panel.setPhase(name);
            panel.setDetail("");
        }

        @Override
        public void detail(String text) {
            panel.setDetail(text);
        }

        @Override
        public void runs(int completed, int estimated) {
            panel.setRuns(completed, estimated);
        }

        @Override
        public void currentRun(long elapsedSeconds, long budgetSeconds) {
            panel.setCurrentRun(elapsedSeconds, budgetSeconds);
        }
    }
}
