package org.goonclient.goondebug.pack;

import org.goonclient.goondebug.util.Http;
import org.goonclient.goondebug.util.Json;
import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

public final class GoonClientCatalog {

    public static final String DEFAULT_BASE_URL = "https://data-v2.polyfrost.org";

    private static final String BUNDLE_METADATA_PATH = "/goonclient/bundles/metadata.json";

    public record Bundle(String name, String minecraftVersion, String loader, String url) {
    }

    public record PackFile(String path, String sha1, String sha512, String url, long size,
                           boolean enabled, boolean hidden, String projectId) {
        public String fileName() {
            int slash = path.lastIndexOf('/');
            return slash < 0 ? path : path.substring(slash + 1);
        }
    }

    public record Pack(String name, String minecraftVersion, String loaderVersion, List<PackFile> files,
                       byte[] archive) {
    }

    private final String baseUrl;
    private final Map<String, Map<String, List<Bundle>>> byVersion = new LinkedHashMap<>();

    private GoonClientCatalog(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public static GoonClientCatalog fetch(String baseUrl) throws IOException {
        GoonClientCatalog catalog = new GoonClientCatalog(trimSlash(baseUrl));
        String json = Http.getString(catalog.baseUrl + BUNDLE_METADATA_PATH);
        Map<String, Object> root = Json.parseObject(json);

        Map<String, Object> versions = Json.asObject(root.get("versions"));
        for (Map.Entry<String, Object> versionEntry : versions.entrySet()) {
            String minecraftVersion = versionEntry.getKey();
            Map<String, List<Bundle>> loaders = new LinkedHashMap<>();

            for (Map.Entry<String, Object> loaderEntry : Json.asObject(versionEntry.getValue()).entrySet()) {
                String loader = loaderEntry.getKey();
                List<Bundle> bundles = new ArrayList<>();
                for (Object item : Json.asArray(loaderEntry.getValue())) {
                    String path = Json.asString(Json.asObject(item).get("path"), null);
                    if (path == null) {
                        continue;
                    }
                    bundles.add(new Bundle(bundleNameOf(path), minecraftVersion, loader,
                            catalog.baseUrl + path));
                }
                loaders.put(loader, bundles);
            }
            catalog.byVersion.put(minecraftVersion, loaders);
        }

        Log.info("GoonClient catalogue: " + catalog.byVersion.size() + " Minecraft versions available");
        return catalog;
    }

    private static String bundleNameOf(String path) {
        String file = path.substring(path.lastIndexOf('/') + 1);
        int dash = file.indexOf('-');
        String name = dash > 0 ? file.substring(0, dash) : file;
        return name.toLowerCase(Locale.ROOT);
    }

    public java.util.Set<String> minecraftVersions() {
        return new TreeSet<>(byVersion.keySet());
    }

    public String latestVersion(String loader) {
        String best = null;
        for (Map.Entry<String, Map<String, List<Bundle>>> entry : byVersion.entrySet()) {
            if (!entry.getValue().containsKey(loader)) {
                continue;
            }
            if (best == null || compareVersions(entry.getKey(), best) > 0) {
                best = entry.getKey();
            }
        }
        return best;
    }

    public List<Bundle> bundles(String minecraftVersion, String loader) {
        Map<String, List<Bundle>> loaders = byVersion.get(minecraftVersion);
        if (loaders == null) {
            return List.of();
        }
        return loaders.getOrDefault(loader, List.of());
    }

    public static Pack fetchPack(Bundle bundle) throws IOException {
        byte[] archive = Http.getBytes(bundle.url());
        String indexJson = Mrpack.readEntry(archive, "modrinth.index.json");
        if (indexJson == null) {
            throw new IOException("no modrinth.index.json inside " + bundle.url());
        }
        Map<String, Object> root = Json.parseObject(indexJson);

        Map<String, Object> dependencies = Json.asObject(root.get("dependencies"));
        String minecraftVersion = Json.asString(dependencies.get("minecraft"), bundle.minecraftVersion());
        String loaderVersion = Json.asString(dependencies.get("fabric-loader"), null);

        List<PackFile> files = new ArrayList<>();
        for (Object item : Json.asArray(root.get("files"))) {
            Map<String, Object> file = Json.asObject(item);
            String path = Json.asString(file.get("path"), null);
            if (path == null) {
                continue;
            }
            List<Object> downloads = Json.asArray(file.get("downloads"));
            if (downloads.isEmpty()) {
                continue;
            }
            Map<String, Object> hashes = Json.asObject(file.get("hashes"));
            files.add(new PackFile(
                    path,
                    Json.asString(hashes.get("sha1"), null),
                    Json.asString(hashes.get("sha512"), null),
                    Json.asString(downloads.get(0), null),
                    Json.asLong(file.get("fileSize"), 0L),
                    Json.asBoolean(file.get("enabled"), true),
                    Json.asBoolean(file.get("hidden"), false),
                    Json.asString(file.get("id"), "")));
        }

        return new Pack(Json.asString(root.get("name"), bundle.name()),
                minecraftVersion, loaderVersion, files, archive);
    }

    public static int compareVersions(String a, String b) {
        String[] left = a.split("[._-]");
        String[] right = b.split("[._-]");
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            int lv = i < left.length ? parse(left[i]) : -1;
            int rv = i < right.length ? parse(right[i]) : -1;
            if (lv != rv) {
                return Integer.compare(lv, rv);
            }
        }
        return a.compareTo(b);
    }

    private static int parse(String value) {
        try {
            return Integer.parseInt(value.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String trimSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
