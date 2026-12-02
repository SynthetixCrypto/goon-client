package org.goonclient.goondebug.gui;

import org.goonclient.goondebug.report.Findings;
import org.goonclient.goondebug.report.ReportWriter;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

final class ResultPanel extends JPanel {

    private final Runnable onRunAgain;
    private final Runnable onClose;

    private final JLabel verdict = Ui.title(" ");
    private final JLabel subtitle = Ui.muted(" ");
    private final JTextArea body = new JTextArea();
    private final JPanel actions = new JPanel();

    ResultPanel(Runnable onRunAgain, Runnable onClose) {
        this.onRunAgain = onRunAgain;
        this.onClose = onClose;

        setLayout(new BorderLayout());
        setBorder(Ui.padding(28, 28, 20, 28));

        JPanel head = Ui.column();
        head.setBorder(Ui.padding(0, 0, 16, 0));
        head.add(Ui.capHeight(verdict));
        head.add(Ui.gap(6));
        head.add(Ui.capHeight(subtitle));
        add(head, BorderLayout.NORTH);

        body.setEditable(false);
        body.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(body);
        scroll.setPreferredSize(new Dimension(760, 340));
        add(scroll, BorderLayout.CENTER);

        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));
        actions.setBorder(Ui.padding(14, 0, 0, 0));
        add(actions, BorderLayout.SOUTH);
    }

    void showResult(Findings findings, Path reportPath) {
        verdict.setText(ReportWriter.shortHeadline(findings));
        verdict.setForeground(findings.conclusion == Findings.Conclusion.FOUND
                ? Ui.BAD : getForeground());

        if (findings.conclusion == Findings.Conclusion.FOUND && !findings.culprits.isEmpty()) {
            subtitle.setText("Try removing "
                    + (findings.culprits.size() == 1 ? "it" : "them")
                    + " from your own installation and see if it helps.");
        } else {
            subtitle.setText("The reasoning is below, with every reading behind it.");
        }

        setBody(read(reportPath));
        rebuildActions(reportPath, "Open report");
    }

    void showFailure(String headline, String detail, Path logPath) {
        verdict.setText(headline);
        verdict.setForeground(Ui.BAD);
        subtitle.setText("Every mod is back on in the instance.");
        setBody(detail + (logPath == null ? "" : "\n\nThe full log is at:\n" + logPath));
        rebuildActions(logPath, "Open log");
    }

    private void setBody(String text) {
        body.setText(text);
        body.setCaretPosition(0);
    }

    private void rebuildActions(Path file, String openLabel) {
        actions.removeAll();

        if (file != null && Files.exists(file)) {
            actions.add(button(openLabel, () -> Ui.open(file)));
            actions.add(Box.createRigidArea(new Dimension(8, 0)));
            actions.add(button("Open folder", () -> Ui.open(file.getParent())));
            actions.add(Box.createRigidArea(new Dimension(8, 0)));
        }
        JButton copy = new JButton("Copy to clipboard");
        copy.addActionListener(event -> {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(body.getText()), null);
            copy.setText("Copied");
        });
        actions.add(copy);

        actions.add(Box.createHorizontalGlue());
        actions.add(button("Run again", onRunAgain));
        actions.add(Box.createRigidArea(new Dimension(8, 0)));
        actions.add(button("Close", onClose));

        actions.revalidate();
        actions.repaint();
    }

    private static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(event -> action.run());
        return button;
    }

    private static String read(Path path) {
        if (path == null) {
            return "No report was written.";
        }
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "The report is at " + path + " but could not be read back: " + e.getMessage();
        }
    }
}
