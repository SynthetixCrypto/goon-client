package org.goonclient.goondebug.gui;

import org.goonclient.goondebug.Config;
import org.goonclient.goondebug.Preflight;
import org.goonclient.goondebug.prism.PrismInstallation;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

final class SetupPanel extends JPanel {

    private final Config config;
    private final Runnable onStart;

    private final JPanel updateBanner = new JPanel(new BorderLayout(12, 0));
    private final JLabel updateText = new JLabel();
    private final JButton updateButton = new JButton("Get it");
    private final JPanel updateRow = Ui.column();

    private final JPanel checkList = Ui.column();
    private final JPanel fixes = new JPanel();
    private final JButton start = new JButton("Start");
    private final JLabel estimate = Ui.muted("");

    private final JRadioButton makeWorld = new JRadioButton("Make a world in the test instance (recommended)");
    private final JRadioButton existingWorld = new JRadioButton("Use a world already in the test instance");
    private final JRadioButton copyWorld = new JRadioButton("Copy one of my own worlds");
    private final JRadioButton onServer = new JRadioButton("Measure on a server");

    private final JTextField worldName = new JTextField(16);
    private final JTextField copyWorldPath = new JTextField(24);
    private final JTextField serverAddress = new JTextField(20);

    private final JSpinner measureSeconds;
    private final JSpinner warmupSeconds;
    private final JSpinner renderDistance;
    private final JSpinner memoryMegabytes;
    private final JCheckBox findAll = new JCheckBox("Keep going after the first culprit is found");
    private final JPanel advanced = Ui.column();
    private final JButton advancedToggle = new JButton("Advanced settings");

    SetupPanel(Config config, Runnable onStart) {
        this.config = config;
        this.onStart = onStart;

        measureSeconds = spinner(config.measureSeconds, 10, 600, 10);
        warmupSeconds = spinner(config.warmupSeconds, 0, 600, 5);
        renderDistance = spinner(config.renderDistance, 2, 32, 1);
        memoryMegabytes = spinner(config.memoryMegabytes, 1024, 32768, 512);

        setLayout(new BorderLayout());
        setBorder(Ui.padding(24, 28, 20, 28));

        add(header(), BorderLayout.NORTH);

        JPanel body = Ui.column();
        body.add(section("Is this machine ready?", checkList));
        body.add(Ui.gap(4));
        fixes.setLayout(new BoxLayout(fixes, BoxLayout.X_AXIS));
        fixes.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(fixes);
        body.add(Ui.gap(18));
        body.add(section("What should it measure?", worldChoice()));
        body.add(Ui.gap(12));
        body.add(advancedSection());

        JScrollPane scroll = new JScrollPane(body,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        add(footer(), BorderLayout.SOUTH);

        wireChanges();
        refresh();
    }


    void showUpdate(String version, String url) {
        updateText.setText("GoonDebug " + version + " is out. This one is " + Config.VERSION + ".");
        for (java.awt.event.ActionListener listener : updateButton.getActionListeners()) {
            updateButton.removeActionListener(listener);
        }
        updateButton.addActionListener(event -> Ui.browse(url));
        updateRow.setVisible(true);
        revalidate();
        repaint();
    }

    private JComponent updateBanner() {
        updateBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 1, 1, Ui.ACCENT),
                Ui.padding(8, 12, 8, 12)));
        updateBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateBanner.add(updateText, BorderLayout.CENTER);
        updateBanner.add(updateButton, BorderLayout.EAST);
        updateRow.add(Ui.capHeight(updateBanner));
        updateRow.add(Ui.gap(12));
        updateRow.setVisible(false);
        return Ui.capHeight(updateRow);
    }

    private JComponent header() {
        JPanel panel = Ui.column();
        panel.setBorder(Ui.padding(0, 0, 18, 0));
        panel.add(updateBanner());
        panel.add(Ui.capHeight(Ui.title("GoonDebug")));
        panel.add(Ui.gap(6));
        panel.add(Ui.capHeight(Ui.wrapped(
                "Finds the mod that is costing you frames. It measures your frame rate in its own "
                        + "Prism Launcher instance and narrows the mod list down until it can name "
                        + "the one responsible. It drives the game itself, so there is nothing to watch.",
                620)));
        return panel;
    }

    private JComponent section(String title, JComponent content) {
        JPanel panel = Ui.column();
        panel.add(Ui.capHeight(Ui.heading(title)));
        panel.add(Ui.gap(8));
        content.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(content);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return Ui.capHeight(panel);
    }

    private JComponent worldChoice() {
        ButtonGroup group = new ButtonGroup();
        for (JRadioButton button : List.of(makeWorld, existingWorld, copyWorld, onServer)) {
            group.add(button);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        makeWorld.setSelected(true);
        worldName.setText(config.worldName);
        Ui.fixed(worldName, 200);
        Ui.fixed(copyWorldPath, 380);
        Ui.fixed(serverAddress, 260);

        JPanel panel = Ui.column();

        panel.add(Ui.capHeight(makeWorld));
        panel.add(Ui.capHeight(indented(Ui.muted(
                "The game starts once to make it, then every run is measured in that same world."))));
        panel.add(Ui.gap(10));

        panel.add(Ui.capHeight(existingWorld));
        panel.add(Ui.capHeight(row(Box.createRigidArea(new Dimension(24, 0)),
                new JLabel("World name:"), worldName)));
        panel.add(Ui.gap(10));

        JButton browse = new JButton("Choose...");
        browse.addActionListener(event -> chooseFolder("Pick a world folder", path -> {
            copyWorldPath.setText(path.toString());
            copyWorld.setSelected(true);
            refresh();
        }));
        panel.add(Ui.capHeight(copyWorld));
        panel.add(Ui.capHeight(row(Box.createRigidArea(new Dimension(24, 0)), copyWorldPath, browse)));
        panel.add(Ui.gap(10));

        panel.add(Ui.capHeight(onServer));
        panel.add(Ui.capHeight(row(Box.createRigidArea(new Dimension(24, 0)),
                new JLabel("Address:"), serverAddress)));
        return panel;
    }

    private JComponent advancedSection() {
        advanced.setVisible(false);
        advanced.setBorder(Ui.padding(10, 4, 0, 0));

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 0, 3, 10);
        c.anchor = GridBagConstraints.WEST;

        addRow(grid, c, 0, "Measure for (seconds)", measureSeconds,
                "Shorter than about 90s measures the warm-up ramp rather than the mods.");
        addRow(grid, c, 1, "Warm up for (seconds)", warmupSeconds, "Discarded before measuring.");
        addRow(grid, c, 2, "Render distance", renderDistance, "");
        addRow(grid, c, 3, "Memory (MB)", memoryMegabytes, "");

        advanced.add(Ui.capHeight(grid));
        advanced.add(Ui.gap(8));
        advanced.add(Ui.capHeight(findAll));

        advancedToggle.setBorderPainted(false);
        advancedToggle.setContentAreaFilled(false);
        advancedToggle.setForeground(Ui.ACCENT);
        advancedToggle.setHorizontalAlignment(JButton.LEFT);
        advancedToggle.setMargin(new Insets(0, 0, 0, 0));
        advancedToggle.setText("▸  Advanced settings");
        advancedToggle.addActionListener(event -> {
            advanced.setVisible(!advanced.isVisible());
            advancedToggle.setText((advanced.isVisible() ? "▾" : "▸") + "  Advanced settings");
            revalidate();
        });

        JPanel panel = Ui.column();
        panel.add(Ui.capHeight(advancedToggle));
        panel.add(advanced);
        return panel;
    }

    private void addRow(JPanel grid, GridBagConstraints c, int y, String label,
                        JComponent field, String hint) {
        c.gridy = y;
        c.gridx = 0;
        grid.add(new JLabel(label), c);
        c.gridx = 1;
        grid.add(field, c);
        c.gridx = 2;
        grid.add(Ui.muted(hint), c);
    }

    private JComponent footer() {
        start.setFont(start.getFont().deriveFont(Font.BOLD, start.getFont().getSize() + 2f));
        start.addActionListener(event -> onStart.run());

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(Ui.padding(16, 0, 0, 0));
        panel.add(estimate, BorderLayout.WEST);
        panel.add(start, BorderLayout.EAST);
        return panel;
    }


    private void wireChanges() {
        Runnable refresh = this::refresh;
        for (JRadioButton button : List.of(makeWorld, existingWorld, copyWorld, onServer)) {
            button.addActionListener(event -> refresh.run());
        }
        findAll.addActionListener(event -> refresh.run());
        for (JSpinner spinner : List.of(measureSeconds, warmupSeconds, renderDistance, memoryMegabytes)) {
            spinner.addChangeListener(event -> refresh.run());
        }
        for (JTextField field : List.of(worldName, copyWorldPath, serverAddress)) {
            field.addActionListener(event -> refresh.run());
            field.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent event) {
                    refresh.run();
                }
            });
        }
    }

    void refresh() {
        applyToConfig();
        enableRelevantFields();

        List<Preflight.Check> checks = Preflight.inspect(config);
        checkList.removeAll();
        for (Preflight.Check check : checks) {
            checkList.add(Ui.capHeight(checkRow(check)));
        }
        checkList.revalidate();
        checkList.repaint();

        rebuildFixes(checks);

        boolean ready = !Preflight.blocked(checks);
        start.setEnabled(ready);
        estimate.setText(ready ? estimateText() : "Sort out the items marked above to start.");

        revalidate();
        repaint();
    }

    private JComponent checkRow(Preflight.Check check) {
        String mark = switch (check.level()) {
            case OK -> "✓";
            case WARN -> "!";
            case BLOCKED -> "✗";
        };
        JLabel icon = new JLabel(mark);
        icon.setFont(icon.getFont().deriveFont(Font.BOLD));
        icon.setForeground(switch (check.level()) {
            case OK -> Ui.GOOD;
            case WARN -> Ui.MUTED;
            case BLOCKED -> Ui.BAD;
        });
        icon.setPreferredSize(new Dimension(18, icon.getPreferredSize().height));

        StringBuilder text = new StringBuilder("<b>").append(escape(check.label())).append("</b>");
        if (!check.detail().isBlank()) {
            text.append("<br><span style='color:#63676E'>")
                    .append(escape(shorten(check.detail()))).append("</span>");
        }
        if (!check.fix().isBlank()) {
            text.append("<br>").append(escape(check.fix()).replace("\n", "<br>"));
        }
        return row(icon, Ui.wrapped(text.toString(), 600));
    }

    private void rebuildFixes(List<Preflight.Check> checks) {
        fixes.removeAll();
        boolean prismBlocked = checks.stream()
                .anyMatch(check -> check.blocking() && check.label().contains("Prism"));
        if (prismBlocked) {
            JButton install = new JButton("Install Prism Launcher");
            install.addActionListener(event -> Ui.browse(Preflight.PRISM_DOWNLOAD));
            JButton locate = new JButton("I already have it - locate...");
            locate.addActionListener(event -> locatePrism());
            fixes.add(Box.createRigidArea(new Dimension(18, 0)));
            fixes.add(install);
            fixes.add(Box.createRigidArea(new Dimension(8, 0)));
            fixes.add(locate);
        }
        boolean reportBlocked = checks.stream()
                .anyMatch(check -> check.blocking() && check.label().startsWith("Reports"));
        if (reportBlocked) {
            JButton choose = new JButton("Choose a folder for reports...");
            choose.addActionListener(event -> chooseFolder("Where should reports go?", path -> {
                config.reportDir = path;
                refresh();
            }));
            fixes.add(Box.createRigidArea(new Dimension(18, 0)));
            fixes.add(choose);
        }
        fixes.add(Box.createHorizontalGlue());
        fixes.setVisible(fixes.getComponentCount() > 1);
        fixes.revalidate();
        fixes.repaint();
    }

    private void locatePrism() {
        chooseFolder("Where is Prism Launcher's data folder? (it contains 'instances')", dataDir -> {
            config.prismDir = dataDir;
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Where is the Prism Launcher program? ("
                    + PrismInstallation.binaryName() + ")");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            Path guess = PrismInstallation.resolveExecutable(dataDir);
            if (PrismInstallation.isProgram(guess)) {
                chooser.setSelectedFile(guess.toFile());
            }
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                Path chosen = PrismInstallation.resolveExecutable(
                        chooser.getSelectedFile().toPath());
                if (!PrismInstallation.isProgram(chosen)) {
                    JOptionPane.showMessageDialog(this,
                            chosen + "\n\nThat is not the Prism Launcher program. Pick "
                                    + PrismInstallation.binaryName() + " itself.",
                            "Not the Prism Launcher program", JOptionPane.WARNING_MESSAGE);
                } else {
                    config.prismExe = chosen;
                }
            }
            refresh();
        });
    }

    private void chooseFolder(String title, Consumer<Path> accept) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File chosen = chooser.getSelectedFile();
            if (chosen != null) {
                accept.accept(chosen.toPath());
            }
        }
    }

    private void enableRelevantFields() {
        worldName.setEnabled(existingWorld.isSelected());
        copyWorldPath.setEnabled(copyWorld.isSelected());
        serverAddress.setEnabled(onServer.isSelected());
    }

    private void applyToConfig() {
        config.copyWorldFrom = copyWorld.isSelected() && !copyWorldPath.getText().isBlank()
                ? Paths.get(copyWorldPath.getText().trim()) : null;
        config.serverAddress = onServer.isSelected() && !serverAddress.getText().isBlank()
                ? serverAddress.getText().trim() : null;
        if (existingWorld.isSelected() && !worldName.getText().isBlank()) {
            config.worldName = worldName.getText().trim();
        } else if (!copyWorld.isSelected()) {
            config.worldName = "goondebug";
        }

        config.measureSeconds = (Integer) measureSeconds.getValue();
        config.warmupSeconds = (Integer) warmupSeconds.getValue();
        config.renderDistance = (Integer) renderDistance.getValue();
        config.simulationDistance = config.renderDistance;
        config.memoryMegabytes = (Integer) memoryMegabytes.getValue();
        config.findAll = findAll.isSelected();
    }

    private String estimateText() {
        int runs = config.estimatedRuns(130);
        Duration total = Duration.ofSeconds((long) runs * config.secondsPerRun());
        long minutes = total.toMinutes();
        String human = minutes < 60 ? minutes + " minutes"
                : minutes / 60 + " h " + minutes % 60 + " min";
        return "About " + human + ". You can leave it running.";
    }

    private static JSpinner spinner(int value, int min, int max, int step) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        spinner.setPreferredSize(new Dimension(88, spinner.getPreferredSize().height));
        return spinner;
    }

    private static JComponent indented(JComponent child) {
        return row(Box.createRigidArea(new Dimension(24, 0)), child);
    }

    private static JPanel row(Component... children) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Component child : children) {
            if (child instanceof JComponent component) {
                component.setAlignmentY(Component.CENTER_ALIGNMENT);
            }
            panel.add(child);
            panel.add(Box.createRigidArea(new Dimension(6, 0)));
        }
        panel.add(Box.createHorizontalGlue());
        return panel;
    }

    private static String shorten(String text) {
        String home = System.getProperty("user.home", "");
        String shortened = !home.isBlank() && text.startsWith(home)
                ? "~" + text.substring(home.length()) : text;
        if (shortened.length() <= 84) {
            return shortened;
        }
        return shortened.substring(0, 40) + " ... " + shortened.substring(shortened.length() - 40);
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    void refreshLater() {
        SwingUtilities.invokeLater(this::refresh);
    }
}
