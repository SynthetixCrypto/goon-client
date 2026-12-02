package org.goonclient.goondebug.pack;

import org.goonclient.goondebug.util.Log;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class Mrpack {

    private static final String OVERRIDES = "overrides/";
    private static final String CLIENT_OVERRIDES = "client-overrides/";

    public static String readEntry(byte[] archive, String entryName) throws IOException {
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(archive))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.getName().equals(entryName)) {
                    return new String(zip.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }
        return null;
    }

    public static int extractOverrides(byte[] archive, Path gameDir) throws IOException {
        int written = 0;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(archive))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) {
                    continue;
                }
                String name = entry.getName();
                String relative;
                if (name.startsWith(OVERRIDES)) {
                    relative = name.substring(OVERRIDES.length());
                } else if (name.startsWith(CLIENT_OVERRIDES)) {
                    relative = name.substring(CLIENT_OVERRIDES.length());
                } else {
                    continue;
                }
                if (relative.isBlank()) {
                    continue;
                }

                Path target = safeResolve(gameDir, relative);
                if (target == null) {
                    Log.warn("skipping override with a suspicious path: " + name);
                    continue;
                }
                Files.createDirectories(target.getParent());
                Files.write(target, zip.readAllBytes());
                written++;
            }
        }
        return written;
    }

    private static Path safeResolve(Path base, String relative) {
        Path resolved = base.resolve(relative).normalize();
        return resolved.startsWith(base.normalize()) ? resolved : null;
    }

}
