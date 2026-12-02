package org.goonclient.goondebug.prism;

import org.goonclient.goondebug.util.Http;
import org.goonclient.goondebug.util.Json;
import org.goonclient.goondebug.util.Log;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ComponentResolver {

    private static final String META_BASE = "https://meta.prismlauncher.org/v1";

    public record Component(String uid, String version, boolean dependencyOnly, boolean important) {
    }

    private final Path metaDir;
    private final Map<String, Map<String, Object>> cache = new LinkedHashMap<>();

    public ComponentResolver(PrismInstallation prism) {
        this.metaDir = prism.dataDir().resolve("meta");
    }

    public List<Component> resolveFabric(String minecraftVersion, String loaderVersion) {
        List<Component> out = new ArrayList<>();

        String lwjglVersion = requiredVersion("net.minecraft", minecraftVersion, "org.lwjgl3", null);
        if (lwjglVersion != null) {
            out.add(new Component("org.lwjgl3", lwjglVersion, true, false));
        }

        out.add(new Component("net.minecraft", minecraftVersion, false, true));

        String intermediary = requiredVersion("net.fabricmc.fabric-loader", loaderVersion,
                "net.fabricmc.intermediary", minecraftVersion);
        if (intermediary != null) {
            out.add(new Component("net.fabricmc.intermediary", intermediary, true, false));
        }

        out.add(new Component("net.fabricmc.fabric-loader", loaderVersion, false, false));

        if (lwjglVersion == null || intermediary == null) {
            Log.warn("could not resolve every Prism component from metadata; "
                    + "Prism will have to fill in the rest at launch");
        } else {
            Log.debug("resolved components: lwjgl3 " + lwjglVersion
                    + ", minecraft " + minecraftVersion
                    + ", intermediary " + intermediary
                    + ", fabric-loader " + loaderVersion);
        }
        return out;
    }

    private String requiredVersion(String uid, String version, String neededUid, String fallback) {
        Map<String, Object> meta = metadata(uid, version);
        if (meta == null) {
            return fallback;
        }
        for (Object entry : Json.asArray(meta.get("requires"))) {
            Map<String, Object> requirement = Json.asObject(entry);
            if (!neededUid.equals(Json.asString(requirement.get("uid"), null))) {
                continue;
            }
            String equals = Json.asString(requirement.get("equals"), null);
            if (equals != null) {
                return equals;
            }
            String suggests = Json.asString(requirement.get("suggests"), null);
            if (suggests != null) {
                return suggests;
            }
            return fallback;
        }
        return null;
    }

    private Map<String, Object> metadata(String uid, String version) {
        String key = uid + "/" + version;
        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        Map<String, Object> parsed = null;
        Path local = metaDir.resolve(uid).resolve(version + ".json");
        try {
            if (Files.isReadable(local)) {
                parsed = Json.parseObject(Files.readString(local));
                Log.debug("component metadata for " + key + " read from Prism's cache");
            }
        } catch (Exception e) {
            Log.debug("could not read cached metadata " + local + ": " + e);
        }

        if (parsed == null) {
            try {
                parsed = Json.parseObject(Http.getString(META_BASE + "/" + uid + "/" + version + ".json"));
                Log.debug("component metadata for " + key + " fetched from " + META_BASE);
            } catch (Exception e) {
                Log.debug("could not fetch metadata for " + key + ": " + e);
            }
        }

        cache.put(key, parsed);
        return parsed;
    }
}
