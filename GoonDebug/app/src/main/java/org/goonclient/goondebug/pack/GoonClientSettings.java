package org.goonclient.goondebug.pack;

import org.goonclient.goondebug.prism.PrismInstance;
import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public final class GoonClientSettings {

    private static final String DEDICATED_MARKER = ".dedicated_directory";

    private static final List<String> FILES = List.of("options.txt", "servers.dat");

    public record Source(Path launcherDir, Path gameDir, String cluster) {
        public String describe() {
            return (cluster == null ? "the shared game folder" : "cluster '" + cluster + "'")
                    + " in " + launcherDir;
        }
    }

    public static Path findDataDir(Path override) {
        if (override != null) {
            return looksLikeGoonClient(override) ? override : null;
        }
        for (Path candidate : candidateDataDirs()) {
            if (looksLikeGoonClient(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static List<Path> candidateDataDirs() {
        String home = System.getProperty("user.home", "");
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        List<Path> out = new ArrayList<>();

        if (os.contains("win")) {
            String localAppData = System.getenv("LOCALAPPDATA");
            Path base = localAppData != null && !localAppData.isBlank()
                    ? Paths.get(localAppData)
                    : Paths.get(home, "AppData", "Local");
            out.add(base.resolve("GoonClient").resolve("GoonClient").resolve("data"));
            out.add(base.resolve("GoonClient").resolve("GoonClient-dev").resolve("data"));
        } else if (os.contains("mac")) {
            Path base = Paths.get(home, "Library", "Application Support");
            out.add(base.resolve("org.GoonClient.GoonClient"));
            out.add(base.resolve("org.GoonClient.GoonClient-dev"));
        } else {
            String xdg = System.getenv("XDG_DATA_HOME");
            Path base = xdg != null && !xdg.isBlank() ? Paths.get(xdg) : Paths.get(home, ".local", "share");
            out.add(base.resolve("goonclient"));
            out.add(base.resolve("goonclient-dev"));
        }
        return out;
    }

    private static boolean looksLikeGoonClient(Path dir) {
        return Files.isDirectory(dir)
                && (Files.isDirectory(dir.resolve("clusters")) || Files.isDirectory(dir.resolve(".minecraft")));
    }

    public static Source locate(Path launcherDir, String minecraftVersion, String loader) {
        Path clusters = launcherDir.resolve("clusters");
        Path bestCluster = null;
        String bestName = null;

        if (Files.isDirectory(clusters)) {
            try (DirectoryStream<Path> entries = Files.newDirectoryStream(clusters)) {
                for (Path entry : entries) {
                    if (!Files.isDirectory(entry)) {
                        continue;
                    }
                    String name = entry.getFileName().toString().toLowerCase(Locale.ROOT);
                    boolean rightLoader = loader == null || name.contains(loader.toLowerCase(Locale.ROOT));
                    boolean rightVersion = minecraftVersion != null && name.contains(minecraftVersion);
                    if (rightVersion && rightLoader) {
                        bestCluster = entry;
                        bestName = entry.getFileName().toString();
                        break;
                    }
                }
            } catch (IOException e) {
                Log.debug("could not read GoonClient's clusters: " + e.getMessage());
            }
        }

        Path shared = launcherDir.resolve(".minecraft");
        if (bestCluster == null) {
            return Files.isDirectory(shared) ? new Source(launcherDir, shared, null) : null;
        }
        Path gameDir = Files.exists(bestCluster.resolve(DEDICATED_MARKER)) ? bestCluster : shared;
        if (!Files.isDirectory(gameDir)) {
            return null;
        }
        return new Source(launcherDir, gameDir, bestName);
    }

    public static int copyInto(PrismInstance instance, Source source) throws IOException {
        Path target = instance.gameDir();
        Files.createDirectories(target);
        int copied = 0;

        for (String fileName : FILES) {
            Path file = source.gameDir().resolve(fileName);
            if (Files.isRegularFile(file)) {
                Files.copy(file, target.resolve(fileName), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                copied++;
            }
        }

        copied += copyTree(source.gameDir().resolve("config"), target.resolve("config"));
        if (source.cluster() != null) {
            Path clusterConfig = source.launcherDir().resolve("clusters")
                    .resolve(source.cluster()).resolve("config");
            if (!clusterConfig.equals(source.gameDir().resolve("config"))) {
                copied += copyTree(clusterConfig, target.resolve("config"));
            }
        }
        return copied;
    }

    private static int copyTree(Path source, Path target) throws IOException {
        if (!Files.isDirectory(source)) {
            return 0;
        }
        int copied = 0;
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path path : paths.toList()) {
                Path destination = target.resolve(source.relativize(path).toString());
                if (Files.isDirectory(path)) {
                    Files.createDirectories(destination);
                } else {
                    Files.createDirectories(destination.getParent());
                    Files.copy(path, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    copied++;
                }
            }
        }
        return copied;
    }
}
