package org.goonclient.goondebug.mods;

import org.goonclient.goondebug.util.Json;
import org.goonclient.goondebug.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class ModScanner {

    private static final List<String> BUILT_IN_IDS = List.of("minecraft", "java", "fabricloader", "fabric-loader");

    private static final int MAX_NESTING_DEPTH = 4;

    public static List<ModJar> scan(Path modsDir) throws IOException {
        List<ModJar> mods = new ArrayList<>();
        Map<String, ModJar> byId = new LinkedHashMap<>();

        try (DirectoryStream<Path> entries = Files.newDirectoryStream(modsDir)) {
            for (Path entry : entries) {
                String fileName = entry.getFileName().toString();
                boolean enabled = fileName.endsWith(".jar");
                boolean disabled = fileName.endsWith(".jar.disabled");
                if (!enabled && !disabled) {
                    continue;
                }
                ModJar mod = read(entry, enabled);
                if (mod == null) {
                    continue;
                }
                ModJar clash = byId.get(mod.id());
                if (clash != null) {
                    Log.warn("two jars both declare mod id '" + mod.id() + "': "
                            + clash.path().getFileName() + " and " + entry.getFileName()
                            + "; keeping the first");
                    continue;
                }
                byId.put(mod.id(), mod);
                mods.add(mod);
            }
        }
        return mods;
    }

    private static ModJar read(Path jarPath, boolean enabled) {
        try (InputStream in = Files.newInputStream(jarPath)) {
            byte[] bytes = in.readAllBytes();
            Map<String, Object> manifest = readManifest(bytes);
            if (manifest == null) {
                Log.debug("no fabric.mod.json in " + jarPath.getFileName() + "; ignoring");
                return null;
            }

            String id = Json.asString(manifest.get("id"), null);
            if (id == null || id.isBlank()) {
                Log.debug("fabric.mod.json without an id in " + jarPath.getFileName() + "; ignoring");
                return null;
            }

            ModJar mod = new ModJar(
                    id,
                    Json.asString(manifest.get("name"), id),
                    Json.asString(manifest.get("version"), ""),
                    jarPath,
                    enabled);

            applyManifest(mod, manifest, true);
            collectNested(mod, bytes, 1);
            return mod;
        } catch (IOException | RuntimeException e) {
            Log.warn("could not read " + jarPath.getFileName() + ": " + e);
            return null;
        }
    }

    private static void applyManifest(ModJar mod, Map<String, Object> manifest, boolean topLevel) {
        for (Object provided : Json.asArray(manifest.get("provides"))) {
            String value = Json.asString(provided, null);
            if (value != null) {
                mod.addProvided(value);
            }
        }
        if (!topLevel) {
            String nestedId = Json.asString(manifest.get("id"), null);
            if (nestedId != null) {
                mod.addProvided(nestedId);
            }
        }
        for (String key : Json.asObject(manifest.get("depends")).keySet()) {
            if (!BUILT_IN_IDS.contains(key)) {
                mod.addDependency(key);
            }
        }
    }

    private static void collectNested(ModJar mod, byte[] jarBytes, int depth) {
        if (depth > MAX_NESTING_DEPTH) {
            return;
        }
        try (ZipInputStream zip = new ZipInputStream(new java.io.ByteArrayInputStream(jarBytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName();
                if (entry.isDirectory() || !name.startsWith("META-INF/jars/") || !name.endsWith(".jar")) {
                    continue;
                }
                byte[] nestedBytes = readAll(zip);
                Map<String, Object> nested = readManifest(nestedBytes);
                if (nested != null) {
                    applyManifest(mod, nested, false);
                    collectNested(mod, nestedBytes, depth + 1);
                }
            }
        } catch (IOException | RuntimeException e) {
            Log.debug("could not walk nested jars of " + mod.path().getFileName() + ": " + e);
        }
    }

    private static Map<String, Object> readManifest(byte[] jarBytes) {
        try (ZipInputStream zip = new ZipInputStream(new java.io.ByteArrayInputStream(jarBytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if ("fabric.mod.json".equals(entry.getName())) {
                    String text = new String(readAll(zip), StandardCharsets.UTF_8);
                    return Json.parseObject(text);
                }
            }
        } catch (IOException | RuntimeException e) {
            return null;
        }
        return null;
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(8192);
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }
}
