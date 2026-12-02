package org.goonclient.goondebug.pack;

import org.goonclient.goondebug.prism.PrismInstance;
import org.goonclient.goondebug.util.Http;
import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class PackInstaller {

    public record InstallResult(Map<String, String> bundleByFileName,
                                Set<String> hiddenFileNames,
                                List<String> excluded,
                                String loaderVersion) {
    }

    public static final List<String> DEFAULT_EXCLUSIONS = List.of("dynamic-fps");

    private static final int PARALLEL_DOWNLOADS = 8;

    public static InstallResult install(PrismInstance instance,
                                        GoonClientCatalog catalog,
                                        String minecraftVersion,
                                        String loader,
                                        List<String> bundleNames,
                                        List<String> exclusions) throws IOException {
        Path modsDir = instance.modsDir();
        Files.createDirectories(modsDir);
        normalise(modsDir);

        Map<String, String> bundleByFileName = new TreeMap<>();
        Set<String> hiddenFileNames = new TreeSet<>();
        List<String> excluded = new ArrayList<>();
        List<Runnable> downloads = new ArrayList<>();
        Map<String, PackFileTarget> planned = new LinkedHashMap<>();
        String loaderVersion = null;

        for (String bundleName : bundleNames) {
            GoonClientCatalog.Bundle bundle = null;
            for (GoonClientCatalog.Bundle candidate : catalog.bundles(minecraftVersion, loader)) {
                if (candidate.name().equals(bundleName)) {
                    bundle = candidate;
                    break;
                }
            }
            if (bundle == null) {
                Log.warn("no '" + bundleName + "' bundle for Minecraft " + minecraftVersion
                        + "; skipping it");
                continue;
            }
            Log.info("reading bundle: " + bundle.name());
            GoonClientCatalog.Pack pack = GoonClientCatalog.fetchPack(bundle);
            if (pack.loaderVersion() != null) {
                loaderVersion = pack.loaderVersion();
            }

            int overrides = Mrpack.extractOverrides(pack.archive(), instance.gameDir());
            if (overrides > 0) {
                Log.debug("  wrote " + overrides + " config file(s) from " + bundle.name());
            }

            for (GoonClientCatalog.PackFile file : pack.files()) {
                if (!file.path().startsWith("mods/")) {
                    continue;
                }
                if (!file.enabled()) {
                    Log.debug("  skipping " + file.fileName() + ": the bundle ships it disabled");
                    continue;
                }
                String reason = exclusionReason(file, exclusions);
                if (reason != null) {
                    excluded.add(file.fileName() + " (" + reason + ")");
                    continue;
                }
                if (planned.containsKey(file.fileName())) {
                    continue;
                }
                planned.put(file.fileName(), new PackFileTarget(file, modsDir.resolve(file.fileName())));
                bundleByFileName.put(file.fileName(), bundle.name());
                if (file.hidden()) {
                    hiddenFileNames.add(file.fileName());
                }
            }
        }

        downloadAll(planned.values());
        removeStrayJars(modsDir, planned.keySet());

        Log.info("installed " + planned.size() + " mods from " + bundleNames.size() + " bundle(s)");
        for (String skipped : excluded) {
            Log.info("excluded " + skipped);
        }
        Log.info(hiddenFileNames.size() + " of them are hidden mods the pack installs for other mods");
        return new InstallResult(bundleByFileName, hiddenFileNames, excluded, loaderVersion);
    }

    private static void normalise(Path modsDir) throws IOException {
        int restored = 0;
        int removed = 0;
        try (DirectoryStream<Path> entries = Files.newDirectoryStream(modsDir, "*.jar.disabled")) {
            for (Path disabled : entries) {
                String name = disabled.getFileName().toString();
                Path enabled = disabled.resolveSibling(
                        name.substring(0, name.length() - ".disabled".length()));
                if (Files.exists(enabled)) {
                    Files.delete(disabled);
                    removed++;
                } else {
                    Files.move(disabled, enabled);
                    restored++;
                }
            }
        }
        if (restored > 0 || removed > 0) {
            Log.info("tidied the mods folder from an earlier run: re-enabled " + restored
                    + ", removed " + removed + " duplicate(s)");
        }
    }

    private record PackFileTarget(GoonClientCatalog.PackFile file, Path target) {
    }

    private static void downloadAll(Iterable<PackFileTarget> targets) throws IOException {
        List<PackFileTarget> list = new ArrayList<>();
        targets.forEach(list::add);
        if (list.isEmpty()) {
            return;
        }

        AtomicInteger done = new AtomicInteger();
        List<IOException> failures = new ArrayList<>();

        try (ExecutorService pool = Executors.newFixedThreadPool(PARALLEL_DOWNLOADS)) {
            List<Future<?>> futures = new ArrayList<>();
            for (PackFileTarget target : list) {
                futures.add(pool.submit(() -> {
                    try {
                        Http.download(target.file().url(), target.target(),
                                target.file().sha1(), target.file().sha512());
                        int n = done.incrementAndGet();
                        if (n % 10 == 0 || n == list.size()) {
                            Log.info("  downloaded " + n + "/" + list.size() + " mods");
                        }
                    } catch (IOException e) {
                        synchronized (failures) {
                            failures.add(new IOException("failed to download "
                                    + target.file().fileName() + ": " + e.getMessage(), e));
                        }
                    }
                }));
            }
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (Exception e) {
                    throw new IOException("download pool failed", e);
                }
            }
        }

        if (!failures.isEmpty()) {
            IOException first = failures.get(0);
            for (IOException failure : failures) {
                Log.error(failure.getMessage());
            }
            throw new IOException(failures.size() + " mod download(s) failed; the first was: "
                    + first.getMessage(), first);
        }
    }

    private static void removeStrayJars(Path modsDir, Set<String> keep) throws IOException {
        try (DirectoryStream<Path> entries = Files.newDirectoryStream(modsDir)) {
            for (Path entry : entries) {
                String name = entry.getFileName().toString();
                String bare = name.endsWith(".disabled")
                        ? name.substring(0, name.length() - ".disabled".length())
                        : name;
                if (!bare.endsWith(".jar") || keep.contains(bare) || bare.startsWith("goondebug-probe")) {
                    continue;
                }
                Log.debug("removing stale jar: " + name);
                Files.deleteIfExists(entry);
            }
        }
    }

    private static String exclusionReason(GoonClientCatalog.PackFile file, List<String> exclusions) {
        String fileName = file.fileName().toLowerCase(Locale.ROOT);
        String normalised = fileName.replace('_', '-');
        for (String exclusion : exclusions) {
            String needle = exclusion.trim().toLowerCase(Locale.ROOT);
            if (needle.isEmpty()) {
                continue;
            }
            if (needle.equalsIgnoreCase(file.projectId())) {
                return "excluded by project id " + exclusion;
            }
            if (normalised.contains(needle.replace('_', '-'))) {
                return "excluded by name '" + exclusion + "'";
            }
        }
        return null;
    }

    public static Path installProbe(PrismInstance instance) throws IOException {
        Path target = instance.modsDir().resolve("goondebug-probe.jar");
        try (InputStream in = PackInstaller.class.getResourceAsStream("/org/goonclient/goondebug/embedded/goondebug-probe.jar")) {
            if (in == null) {
                throw new IOException("""
                        The FPS probe mod is missing from this jar.
                        Rebuild with ./gradlew :app:jar so the probe is bundled.""");
            }
            Files.createDirectories(target.getParent());
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        Log.info("installed the FPS probe mod");
        return target;
    }
}
