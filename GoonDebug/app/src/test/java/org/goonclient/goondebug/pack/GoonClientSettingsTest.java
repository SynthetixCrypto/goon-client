package org.goonclient.goondebug.pack;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.goonclient.goondebug.FakePrism;
import org.goonclient.goondebug.prism.PrismInstallation;
import org.goonclient.goondebug.prism.PrismInstance;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoonClientSettingsTest {

    private static Path goonClient(Path root, String clusterName, boolean dedicated) throws IOException {
        Path shared = root.resolve(".minecraft");
        Files.createDirectories(shared.resolve("config"));
        Files.writeString(shared.resolve("options.txt"), "fov:0.75\nrenderDistance:32\nguiScale:3\n");
        Files.writeString(shared.resolve("config").resolve("goonconfig.json"), "{\"blur\":true}");
        Files.writeString(shared.resolve("servers.dat"), "not really nbt");

        Path cluster = root.resolve("clusters").resolve(clusterName);
        Files.createDirectories(cluster.resolve("config"));
        Files.writeString(cluster.resolve("config").resolve("fabric_loader_dependencies.json"), "{}");
        if (dedicated) {
            Files.createDirectories(cluster);
            Files.writeString(cluster.resolve(".dedicated_directory"), "");
            Files.writeString(cluster.resolve("options.txt"), "fov:0.25\n");
        }
        return root;
    }

    private static PrismInstance instance(Path prismDir) throws IOException {
        Files.createDirectories(prismDir.resolve("instances"));
        Path exe = FakePrism.launcher(prismDir);
        PrismInstallation prism = PrismInstallation.locate(prismDir, exe);
        return PrismInstance.createOrUpdate(prism, "GoonDebug", "GoonDebug", "26.2", "0.19.3",
                4096, 1280, 720, null, List.of());
    }

    @Test
    @DisplayName("the cluster for the version being measured is preferred")
    void picksTheMatchingCluster(@TempDir Path temp) throws Exception {
        Path data = goonClient(temp.resolve("goonclient"), "26.2 Fabric", false);
        Files.createDirectories(data.resolve("clusters").resolve("1.21.1 Fabric"));

        GoonClientSettings.Source source = GoonClientSettings.locate(data, "26.2", "fabric");

        assertNotNull(source);
        assertEquals("26.2 Fabric", source.cluster());
        assertEquals(data.resolve(".minecraft"), source.gameDir());
    }

    @Test
    @DisplayName("a cluster with its own game folder is read from there, not the shared one")
    void honoursDedicatedClusters(@TempDir Path temp) throws Exception {
        Path data = goonClient(temp.resolve("goonclient"), "26.2 Fabric", true);

        GoonClientSettings.Source source = GoonClientSettings.locate(data, "26.2", "fabric");

        assertNotNull(source);
        assertEquals(data.resolve("clusters").resolve("26.2 Fabric"), source.gameDir());
    }

    @Test
    @DisplayName("a directory that is not a GoonClient installation is not treated as one")
    void ignoresSomethingElseEntirely(@TempDir Path temp) throws Exception {
        Files.createDirectories(temp.resolve("empty"));
        assertNull(GoonClientSettings.findDataDir(temp.resolve("empty")));
        assertNull(GoonClientSettings.findDataDir(temp.resolve("does-not-exist")));
    }

    @Test
    @DisplayName("options, mod configs and the cluster's own overrides all come across")
    void copiesTheSettingsThatMatter(@TempDir Path temp) throws Exception {
        Path data = goonClient(temp.resolve("goonclient"), "26.2 Fabric", false);
        PrismInstance instance = instance(temp.resolve("prism"));

        GoonClientSettings.Source source = GoonClientSettings.locate(data, "26.2", "fabric");
        int copied = GoonClientSettings.copyInto(instance, source);

        assertTrue(copied >= 4, "expected options, servers and two configs, got " + copied);
        assertTrue(Files.exists(instance.gameDir().resolve("options.txt")));
        assertTrue(Files.exists(instance.gameDir().resolve("servers.dat")));
        assertTrue(Files.exists(instance.gameDir().resolve("config").resolve("goonconfig.json")));
        assertTrue(Files.exists(instance.gameDir().resolve("config")
                        .resolve("fabric_loader_dependencies.json")),
                "a bundle's own config override is part of the user's setup too");
    }

    @Test
    @DisplayName("the benchmark forces only what it must, and keeps the rest of your settings")
    void benchmarkOptionsAreLaidOverYours(@TempDir Path temp) throws Exception {
        Path data = goonClient(temp.resolve("goonclient"), "26.2 Fabric", false);
        PrismInstance instance = instance(temp.resolve("prism"));
        GoonClientSettings.copyInto(instance, GoonClientSettings.locate(data, "26.2", "fabric"));

        instance.rememberOptionsBaseline();
        instance.writeBenchmarkOptions(12, 12);
        Map<String, String> options = readOptions(instance.gameDir().resolve("options.txt"));

        assertEquals("0.75", options.get("fov"), "a setting the benchmark does not care about is yours");
        assertEquals("12", options.get("renderDistance"));
        assertEquals("260", options.get("maxFps"));
        assertEquals("false", options.get("enableVsync"));
    }

    @Test
    @DisplayName("a mod that rewrites a video setting cannot carry it into the next run")
    void everyRunStartsFromTheSameSettings(@TempDir Path temp) throws Exception {
        Path data = goonClient(temp.resolve("goonclient"), "26.2 Fabric", false);
        PrismInstance instance = instance(temp.resolve("prism"));
        GoonClientSettings.copyInto(instance, GoonClientSettings.locate(data, "26.2", "fabric"));
        instance.rememberOptionsBaseline();

        Files.writeString(instance.gameDir().resolve("options.txt"), "fov:0.1\nmaxFps:30\n");
        instance.writeBenchmarkOptions(12, 12);

        Map<String, String> options = readOptions(instance.gameDir().resolve("options.txt"));
        assertEquals("0.75", options.get("fov"), "the run starts from your settings, not the last run's");
        assertEquals("260", options.get("maxFps"));
    }

    private static Map<String, String> readOptions(Path file) throws IOException {
        return Files.readAllLines(file).stream()
                .filter(line -> line.indexOf(':') > 0)
                .collect(java.util.stream.Collectors.toMap(
                        line -> line.substring(0, line.indexOf(':')),
                        line -> line.substring(line.indexOf(':') + 1),
                        (first, second) -> second));
    }
}
