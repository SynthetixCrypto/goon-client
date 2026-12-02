package org.goonclient.goondebug.gui;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

final class RunPanel extends JPanel {

    private static final int MAX_LOG_CHARS = 400_000;
    private static final int TRIM_TO_CHARS = 300_000;

    private final JLabel phase = Ui.title("Starting");
    private final JLabel detail = Ui.muted("");
    private final JProgressBar runsBar = new JProgressBar();
    private final JProgressBar currentBar = new JProgressBar();
    private final JLabel currentLabel = Ui.muted("");
    private final JTextArea log = new JTextArea();
    private final JScrollPane logScroll = new JScrollPane(log);
    private final JButton detailsToggle = new JButton("▸  Show details");
    private final JButton stop = new JButton("Stop");

    RunPanel(Runnable onStop) {
        setLayout(new BorderLayout());
        setBorder(Ui.padding(28, 28, 20, 28));

        add(top(), BorderLayout.NORTH);
        add(logArea(), BorderLayout.CENTER);

        stop.addActionListener(event -> {
            stop.setEnabled(false);
            stop.setText("Stopping...");
            onStop.run();
        });
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBorder(Ui.padding(14, 0, 0, 0));
        footer.add(Ui.muted("Stopping puts every mod back where it was."), BorderLayout.WEST);
        footer.add(stop, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    private JComponent top() {
        JPanel panel = Ui.column();
        panel.setBorder(Ui.padding(0, 0, 16, 0));

        panel.add(Ui.capHeight(phase));
        panel.add(Ui.gap(6));
        panel.add(Ui.capHeight(detail));
        panel.add(Ui.gap(16));

        runsBar.setStringPainted(true);
        runsBar.setString("preparing");
        runsBar.setIndeterminate(true);
        panel.add(Ui.capHeight(runsBar));
        panel.add(Ui.gap(10));

        currentBar.setMaximum(1000);
        currentBar.setVisible(false);
        panel.add(Ui.capHeight(currentBar));
        panel.add(Ui.gap(4));
        panel.add(Ui.capHeight(currentLabel));
        return panel;
    }

    private JComponent logArea() {
        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        log.setLineWrap(false);
        logScroll.setVisible(false);
        logScroll.setPreferredSize(new Dimension(760, 260));

        detailsToggle.setBorderPainted(false);
        detailsToggle.setContentAreaFilled(false);
        detailsToggle.setForeground(Ui.ACCENT);
        detailsToggle.setMargin(new Insets(0, 0, 0, 0));
        detailsToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailsToggle.addActionListener(event -> {
            logScroll.setVisible(!logScroll.isVisible());
            detailsToggle.setText((logScroll.isVisible() ? "▾" : "▸") + "  Show details");
            revalidate();
        });

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(detailsToggle);
        panel.add(Ui.gap(6));
        panel.add(logScroll);
        panel.setBorder(BorderFactory.createEmptyBorder());
        return panel;
    }


    void setPhase(String text) {
        SwingUtilities.invokeLater(() -> phase.setText(text));
    }

    void setDetail(String text) {
        SwingUtilities.invokeLater(() -> detail.setText(text));
    }

    void setRuns(int completed, int estimated) {
        SwingUtilities.invokeLater(() -> {
            runsBar.setIndeterminate(false);
            runsBar.setMaximum(Math.max(1, estimated));
            runsBar.setValue(Math.min(completed, estimated));
            runsBar.setString("run " + completed + " of about " + estimated);
        });
    }

    void setCurrentRun(long elapsed, long budget) {
        SwingUtilities.invokeLater(() -> {
            if (elapsed < 0 || budget <= 0) {
                currentBar.setVisible(false);
                currentLabel.setText("");
                return;
            }
            currentBar.setVisible(true);
            currentBar.setValue((int) Math.min(1000, elapsed * 1000 / budget));
            currentLabel.setText("this run: " + clock(elapsed) + " of up to " + clock(budget));
        });
    }

    void append(String line) {
        SwingUtilities.invokeLater(() -> {
            log.append(line);
            log.append("\n");
            trim();
            if (logScroll.getVerticalScrollBar().getValue()
                    + logScroll.getVerticalScrollBar().getVisibleAmount()
                    >= logScroll.getVerticalScrollBar().getMaximum() - 40) {
                log.setCaretPosition(log.getDocument().getLength());
            }
        });
    }

    private void trim() {
        int length = log.getDocument().getLength();
        if (length <= MAX_LOG_CHARS) {
            return;
        }
        try {
            log.getDocument().remove(0, length - TRIM_TO_CHARS);
        } catch (BadLocationException ignored) {
        }
    }

    void finished() {
        SwingUtilities.invokeLater(() -> {
            stop.setEnabled(false);
            currentBar.setVisible(false);
            currentLabel.setText("");
        });
    }

    private static String clock(long seconds) {
        return seconds < 60 ? seconds + "s"
                : (seconds / 60) + "m" + String.format("%02d", seconds % 60) + "s";
    }
}
