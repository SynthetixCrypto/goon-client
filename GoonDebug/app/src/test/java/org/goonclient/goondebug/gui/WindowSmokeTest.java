package org.goonclient.goondebug.gui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.goonclient.goondebug.Config;
import org.goonclient.goondebug.report.Findings;

import javax.swing.SwingUtilities;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WindowSmokeTest {

    private static void onEventThread(Runnable work) throws Exception {
        SwingUtilities.invokeAndWait(work);
    }

    private static boolean updateStripShowing(java.awt.Container root) {
        java.awt.Component found = find(root, "Get it");
        for (java.awt.Component c = found; c != null && c != root.getParent(); c = c.getParent()) {
            if (!c.isVisible()) {
                return false;
            }
        }
        return found != null;
    }

    private static java.awt.Component find(java.awt.Container root, String buttonText) {
        for (java.awt.Component child : root.getComponents()) {
            if (child instanceof javax.swing.JButton button && buttonText.equals(button.getText())) {
                return button;
            }
            if (child instanceof java.awt.Container container) {
                java.awt.Component found = find(container, buttonText);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    @DisplayName("the setup screen builds, runs its checks, and refuses to start when one blocks")
    void setupScreenReflectsTheChecks(@TempDir Path temp) throws Exception {
        Config config = new Config();
        config.prismDir = temp.resolve("no-prism-here");
        config.reportDir = temp.resolve("reports");

        onEventThread(() -> {
            SetupPanel panel = new SetupPanel(config, () -> {
                throw new AssertionError("Start should not be reachable while a check blocks");
            });
            panel.setSize(880, 720);
            panel.doLayout();
            assertFalse(startButtonEnabled(panel), "Start must stay disabled while Prism is missing");
        });
    }

    @Test
    @DisplayName("the update strip stays hidden until there is an update, then shows one")
    void setupScreenShowsAnUpdateWhenThereIsOne(@TempDir Path temp) throws Exception {
        Config config = new Config();
        config.prismDir = temp.resolve("no-prism-here");
        config.reportDir = temp.resolve("reports");

        onEventThread(() -> {
            SetupPanel panel = new SetupPanel(config, () -> {
            });
            panel.setSize(880, 720);
            panel.doLayout();
            assertFalse(updateStripShowing(panel), "no update means no strip");

            panel.showUpdate("9.9.9", "https://github.com/Polyfrost/PolyDebug/releases/tag/9.9.9");
            panel.doLayout();
            assertTrue(updateStripShowing(panel), "an update should put the strip on screen");
        });
    }

    @Test
    @DisplayName("the running screen accepts every progress update without a window")
    void runningScreenTakesProgress() throws Exception {
        RunPanel panel = new RunPanel(() -> {
        });
        panel.setPhase("Bisecting");
        panel.setDetail("narrowing down");
        panel.setRuns(3, 17);
        panel.setCurrentRun(42, 465);
        panel.setCurrentRun(-1, -1);
        panel.append("a line of log");
        panel.finished();
        onEventThread(() -> panel.setSize(880, 560));
    }

    @Test
    @DisplayName("every way a search can end has something to show")
    void resultScreenHandlesEveryConclusion() throws Exception {
        onEventThread(() -> {
            ResultPanel panel = new ResultPanel(() -> {
            }, () -> {
            });
            for (Findings.Conclusion conclusion : Findings.Conclusion.values()) {
                Findings findings = new Findings();
                findings.conclusion = conclusion;
                if (conclusion == Findings.Conclusion.FOUND) {
                    findings.culprits.add(new Findings.Culprit("goonblur", "GoonBlur 1.2", "qol", 1, true));
                }
                panel.showResult(findings, null);
            }
            panel.showFailure("Stopped.", "nothing measured", null);
            panel.setSize(880, 620);
            panel.doLayout();
        });
    }

    @Test
    @DisplayName("a conclusion the report can describe, the window can describe too")
    void headlinesExistForEveryConclusion() {
        for (Findings.Conclusion conclusion : Findings.Conclusion.values()) {
            Findings findings = new Findings();
            findings.conclusion = conclusion;
            String headline = org.goonclient.goondebug.report.ReportWriter.shortHeadline(findings);
            assertTrue(headline != null && !headline.isBlank(), "no headline for " + conclusion);
        }
    }

    private static boolean startButtonEnabled(java.awt.Container container) {
        for (java.awt.Component child : container.getComponents()) {
            if (child instanceof javax.swing.JButton button && "Start".equals(button.getText())) {
                return button.isEnabled();
            }
            if (child instanceof java.awt.Container nested && startButtonEnabled(nested)) {
                return true;
            }
        }
        return false;
    }
}
