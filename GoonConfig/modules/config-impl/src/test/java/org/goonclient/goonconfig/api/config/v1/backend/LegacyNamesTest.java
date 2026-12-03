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

package org.goonclient.goonconfig.api.config.v1.backend;

import org.goonclient.goonconfig.api.config.v1.backend.impl.FileBackend;
import org.goonclient.goonconfig.api.config.v1.backend.impl.LegacyNames;
import org.goonclient.goonconfig.api.config.v1.serialize.impl.FileSerializer;
import org.goonclient.goonconfig.api.config.v1.serialize.impl.NightConfigSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

// configs written before the rename store org.polyfrost class names and must keep loading
class LegacyNamesTest {
    private static final String OLD_TREE = "org.polyfrost.oneconfig.api.config.v1.Tree";
    private static final String NEW_TREE = "org.goonclient.goonconfig.api.config.v1.Tree";

    @TempDir
    Path tempDir;

    @Test
    void renamesClassesThatExistUnderTheNewName() {
        assertEquals("{\"c\":\"" + NEW_TREE + "\"}", LegacyNames.migrate("{\"c\":\"" + OLD_TREE + "\"}"));
    }

    @Test
    void keepsWhatFollowsTheClassName() {
        assertEquals(NEW_TREE + ".SOME_CONSTANT", LegacyNames.migrate(OLD_TREE + ".SOME_CONSTANT"));
    }

    @Test
    void renamesPolyPrefixedTypes() {
        assertEquals("org.goonclient.compose.render.GoonColor", LegacyNames.migrate("org.polyfrost.compose.render.PolyColor"));
    }

    @Test
    void leavesNamesThatWereNeverRenamed() {
        String text = "org.polyfrost.polyui.PolyUI and com.example.Other";
        assertSame(text, LegacyNames.migrate(text));
    }

    @Test
    @SuppressWarnings("unchecked") // NightConfigSerializer.ALL holds only string serializers
    void restoresConfigsResetOnlyBecauseOfOldNames() throws Exception {
        Path reset = tempDir.resolve("a.json.corrupted");
        Path broken = tempDir.resolve("b.json.corrupted");
        Files.write(reset, ("{\"class\":\"" + OLD_TREE + "\"}").getBytes(StandardCharsets.UTF_8));
        Files.write(broken, "{ not json".getBytes(StandardCharsets.UTF_8));

        new FileBackend(tempDir, (FileSerializer<String>[]) NightConfigSerializer.ALL);

        Path restored = tempDir.resolve("a.json");
        assertTrue(Files.exists(restored));
        assertFalse(Files.exists(reset));
        assertTrue(new String(Files.readAllBytes(restored), StandardCharsets.UTF_8).contains(NEW_TREE));
        assertTrue(Files.exists(broken));
        assertFalse(Files.exists(tempDir.resolve("b.json")));
    }

    @Test
    void copiesTheOldFolderWithoutOverwriting() throws Exception {
        Path legacy = Files.createDirectories(tempDir.resolve("oneconfig/sub"));
        Path current = Files.createDirectories(tempDir.resolve("goonconfig"));
        Files.write(legacy.resolve("kept.json"), "old".getBytes(StandardCharsets.UTF_8));
        Files.write(tempDir.resolve("oneconfig/profiles.json"), "old".getBytes(StandardCharsets.UTF_8));
        Files.write(current.resolve("profiles.json"), "new".getBytes(StandardCharsets.UTF_8));

        LegacyNames.adoptFolder(tempDir.resolve("oneconfig"), current);

        assertEquals("old", new String(Files.readAllBytes(current.resolve("sub/kept.json")), StandardCharsets.UTF_8));
        assertEquals("new", new String(Files.readAllBytes(current.resolve("profiles.json")), StandardCharsets.UTF_8));
        assertTrue(Files.exists(legacy.resolve("kept.json")));
    }
}
