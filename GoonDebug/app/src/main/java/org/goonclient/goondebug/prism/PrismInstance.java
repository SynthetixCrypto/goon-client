package org.goonclient.goondebug.prism;

import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PrismInstance {

    private final Path root;
    private final String id;

    private PrismInstance(Path root, String id) {
        this.root = root;
        this.id = id;
    }

    public String id() {
        return id;
    }

    public Path root() {
        return root;
    }

    public Path gameDir() {
        Path dotted = root.resolve(".minecraft");
        return Files.isDirectory(dotted) ? dotted : root.resolve("minecraft");
    }

    public Path modsDir() {
        return gameDir().resolve("mods");
    }

    public Path savesDir() {
        return gameDir().resolve("saves");
    }

    public Path probeDir() {
        return gameDir().resolve(PROBE_DIRECTORY);
    }

    public static final String PROBE_DIRECTORY = "goondebug";

    public static PrismInstance createOrUpdate(PrismInstallation prism, String id, String displayName,
                                               String minecraftVersion, String loaderVersion,
                                               int memoryMegabytes, int windowWidth, int windowHeight,
                                               String javaPath,
                                               List<ComponentResolver.Component> components) throws IOException {
        Path root = prism.instancesDir().resolve(id);
        boolean fresh = !Files.isDirectory(root);
        Files.createDirectories(root);

        PrismInstance instance = new PrismInstance(root, id);
        Files.createDirectories(instance.gameDir());
        Files.createDirectories(instance.modsDir());
        Files.createDirectories(instance.probeDir());

        writeMmcPack(root, components);
        writeInstanceCfg(root, displayName, memoryMegabytes, windowWidth, windowHeight, javaPath);

        Log.info((fresh ? "created" : "updated") + " Prism instance '" + id
                + "' (Minecraft " + minecraftVersion + ", Fabric " + loaderVersion + ")");
        return instance;
    }

    private static void writeMmcPack(Path root, List<ComponentResolver.Component> components)
            throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n    \"components\": [\n");
        for (int i = 0; i < components.size(); i++) {
            ComponentResolver.Component c = components.get(i);
            sb.append("        {\n");
            if (c.dependencyOnly()) {
                sb.append("            \"dependencyOnly\": true,\n");
            }
            if (c.important()) {
                sb.append("            \"important\": true,\n");
            }
            sb.append("            \"uid\": \"").append(c.uid()).append("\",\n");
            sb.append("            \"version\": \"").append(c.version()).append("\"\n");
            sb.append("        }").append(i < components.size() - 1 ? ",\n" : "\n");
        }
        sb.append("    ],\n    \"formatVersion\": 1\n}\n");
        Files.writeString(root.resolve("mmc-pack.json"), sb.toString(), StandardCharsets.UTF_8);
    }

    private static void writeInstanceCfg(Path root, String displayName, int memoryMegabytes,
                                         int windowWidth, int windowHeight, String javaPath) throws IOException {
        Map<String, String> cfg = new LinkedHashMap<>();
        cfg.put("InstanceType", "OneSix");
        cfg.put("ConfigVersion", "1.3");
        cfg.put("name", displayName);
        cfg.put("notes", "Created by GoonDebug. Safe to delete once the search is finished.");

        cfg.put("OverrideMemory", "true");
        cfg.put("MinMemAlloc", Integer.toString(memoryMegabytes));
        cfg.put("MaxMemAlloc", Integer.toString(memoryMegabytes));

        cfg.put("OverrideWindow", "true");
        cfg.put("LaunchMaximized", "false");
        cfg.put("MinecraftWinWidth", Integer.toString(windowWidth));
        cfg.put("MinecraftWinHeight", Integer.toString(windowHeight));

        cfg.put("OverrideConsole", "true");
        cfg.put("ShowConsole", "false");
        cfg.put("ShowConsoleOnError", "false");
        cfg.put("AutoCloseConsole", "true");

        if (javaPath != null && !javaPath.isBlank()) {
            cfg.put("OverrideJavaLocation", "true");
            cfg.put("JavaPath", javaPath);
        }

        StringBuilder sb = new StringBuilder("[General]\n");
        cfg.forEach((key, value) -> sb.append(key).append('=').append(value).append('\n'));
        Files.writeString(root.resolve("instance.cfg"), sb.toString(), StandardCharsets.UTF_8);
    }

    public void rememberOptionsBaseline() throws IOException {
        Path options = gameDir().resolve("options.txt");
        if (!Files.isRegularFile(options)) {
            return;
        }
        Files.createDirectories(probeDir());
        Files.copy(options, optionsBaseline(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Log.debug("kept a copy of options.txt to start every run from");
    }

    private Path optionsBaseline() {
        return probeDir().resolve("options-baseline.txt");
    }

    public void writeBenchmarkOptions(int renderDistance, int simulationDistance) throws IOException {
        Map<String, String> options = readBaseline();

        options.put("maxFps", "260");
        options.put("enableVsync", "false");
        options.put("pauseOnLostFocus", "false");
        options.put("inactivityFpsLimit", "\"minimized\"");
        options.put("fullscreen", "false");

        options.put("renderDistance", Integer.toString(renderDistance));
        options.put("simulationDistance", Integer.toString(simulationDistance));
        options.put("entityDistanceScaling", "1.0");
        options.put("guiScale", "2");
        options.put("gamma", "1.0");
        options.put("bobView", "false");
        options.put("screenEffectScale", "0.0");

        options.put("tutorialStep", "none");
        options.put("skipMultiplayerWarning", "true");
        options.put("onboardAccessibility", "false");
        options.put("narrator", "0");
        options.put("realmsNotifications", "false");

        options.put("soundCategory_master", "0.0");

        StringBuilder sb = new StringBuilder();
        options.forEach((key, value) -> sb.append(key).append(':').append(value).append('\n'));
        Files.writeString(gameDir().resolve("options.txt"), sb.toString(), StandardCharsets.UTF_8);
    }

    private Map<String, String> readBaseline() throws IOException {
        Map<String, String> options = new LinkedHashMap<>();
        Path baseline = optionsBaseline();
        if (!Files.isRegularFile(baseline)) {
            return options;
        }
        for (String line : Files.readAllLines(baseline, StandardCharsets.UTF_8)) {
            int colon = line.indexOf(':');
            if (colon > 0) {
                options.put(line.substring(0, colon), line.substring(colon + 1));
            }
        }
        return options;
    }

    public static void ensureListed(PrismInstallation prism, String id) throws IOException {
        Path groups = prism.instancesDir().resolve("instgroups.json");
        if (!Files.exists(groups)) {
            Files.writeString(groups, """
                    {
                        "formatVersion": "1",
                        "groups": {
                        }
                    }
                    """, StandardCharsets.UTF_8);
        }
    }
}
