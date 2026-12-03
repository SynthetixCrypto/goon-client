/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2026 Polyfrost.
 *   <https://polyfrost.org> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.org/legal/oneconfig/additional-terms>
 */

package org.goonclient.goonconfig.api.config.v1.backend.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads data saved before the rename from Polyfrost/OneConfig names to Goon Client names.
 * <p>
 * Config files store class names ({@code org.polyfrost.oneconfig.api.hud.v1...}), so without this every
 * config written by an older build fails to load and is reset. A name is only rewritten when the renamed
 * class exists, so names that were never renamed (PolyUI, third-party mods) are left alone.
 */
public final class LegacyNames {
    private static final Logger LOGGER = LogManager.getLogger("Goon Config/Legacy Names");
    // written with character classes instead of backslash escapes, e.g. [.] for a literal dot
    private static final Pattern NAME = Pattern.compile("(?<![A-Za-z0-9_$.])(?:org|cc)[.]polyfrost(?:[.][A-Za-z_$][A-Za-z0-9_$]*)+");
    private static final Pattern POLY_PACKAGE = Pattern.compile("(?<=[.])poly(?=[a-z])");
    private static final Pattern POLY_TYPE = Pattern.compile("(?<=[.$])Poly(?=[A-Z])");
    private static final Pattern DOT = Pattern.compile("[.]");
    private static final Map<String, String> TRANSLATED = new ConcurrentHashMap<>();

    private LegacyNames() {
    }

    public static boolean mayContain(String text) {
        return text.contains("polyfrost.");
    }

    /**
     * @return the text with every old class name whose renamed class exists replaced, or the same instance if none was
     */
    public static String migrate(String text) {
        if (!mayContain(text)) return text;
        Matcher m = NAME.matcher(text);
        StringBuilder out = new StringBuilder(text.length());
        boolean changed = false;
        while (m.find()) {
            String old = m.group();
            String now = TRANSLATED.computeIfAbsent(old, LegacyNames::translate);
            changed |= !now.equals(old);
            m.appendReplacement(out, Matcher.quoteReplacement(now));
        }
        if (!changed) return text;
        m.appendTail(out);
        return out.toString();
    }

    static String translate(String old) {
        String renamed = "org.goonclient." + old.substring(old.indexOf("polyfrost.") + "polyfrost.".length());
        renamed = renamed.replace("oneconfig", "goonconfig").replace("OneConfig", "GoonConfig");
        renamed = POLY_PACKAGE.matcher(renamed).replaceAll("goon");
        renamed = POLY_TYPE.matcher(renamed).replaceAll("Goon");
        String[] oldParts = DOT.split(old);
        String[] parts = DOT.split(renamed);
        if (parts.length != oldParts.length) return old;
        // names can end in an enum constant or a field after the class: rename only the class and keep the rest
        for (int i = parts.length; i >= 3; i--) {
            String type = String.join(".", Arrays.copyOf(parts, i));
            if (!classExists(type)) continue;
            String[] rest = Arrays.copyOfRange(oldParts, i, oldParts.length);
            return rest.length == 0 ? type : type + "." + String.join(".", rest);
        }
        return old;
    }

    private static boolean classExists(String name) {
        String resource = name.replace('.', '/') + ".class";
        ClassLoader own = LegacyNames.class.getClassLoader();
        if (own != null && own.getResource(resource) != null) return true;
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        return context != null && context != own && context.getResource(resource) != null;
    }

    /**
     * Puts back configs that a build without this class gave up on and renamed to {@code .corrupted} only because
     * they used old names. The original is never overwritten.
     *
     * @param canLoad whether the migrated text parses for the file it would be restored to
     */
    static void restoreCorrupted(Path folder, BiPredicate<Path, String> canLoad) {
        if (!Files.isDirectory(folder)) return;
        try {
            Files.walkFileTree(folder, Collections.emptySet(), 4, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    String name = file.getFileName().toString();
                    if (!attrs.isRegularFile() || !name.endsWith(".corrupted")) return FileVisitResult.CONTINUE;
                    Path original = file.resolveSibling(name.substring(0, name.length() - ".corrupted".length()));
                    if (Files.exists(original)) return FileVisitResult.CONTINUE;
                    try {
                        String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                        String migrated = migrate(text);
                        if (migrated == text || !canLoad.test(original, migrated)) return FileVisitResult.CONTINUE;
                        Files.write(original, migrated.getBytes(StandardCharsets.UTF_8));
                        Files.delete(file);
                        LOGGER.info("Restored {} saved before the rename", folder.relativize(original));
                    } catch (Exception e) {
                        LOGGER.warn("Could not restore {}", file, e);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            LOGGER.warn("Could not look for configs to restore in {}", folder, e);
        }
    }

    /**
     * Copies files from the folder older builds used into the current one, skipping any the current one already has.
     * The old folder is left as it was, so going back to an older build still works.
     */
    public static void adoptFolder(Path legacy, Path current) {
        if (!Files.isDirectory(legacy)) return;
        try {
            Files.walkFileTree(legacy, new SimpleFileVisitor<Path>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    Path target = current.resolve(legacy.relativize(file).toString());
                    if (attrs.isRegularFile() && !Files.exists(target)) {
                        Files.createDirectories(target.getParent());
                        Files.copy(file, target, StandardCopyOption.COPY_ATTRIBUTES);
                        LOGGER.info("Copied {} from {}", legacy.relativize(file), legacy);
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            LOGGER.warn("Could not copy settings from {}", legacy, e);
        }
    }
}
