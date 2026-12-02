package org.goonclient.goonconfig.internal.ui.themes;

import org.goonclient.goonconfig.api.config.v1.ConfigManager;
import org.goonclient.goonconfig.internal.ThemeConfig;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ThemeMigrationTest {
    private static final ThemeConfig CONFIG = new ThemeConfig();

    @Test
    @Order(1)
    void themeLoadBeforeConfigInitKeepsRename() throws Exception {
        Path file = Path.of("config", "themes.json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, "{\"activeTheme\":\"GoonGlass Light\"}");
        ThemeRegistry.INSTANCE.loadFromConfig();
        CONFIG.preload();
        ThemeRegistry.INSTANCE.loadFromConfig();
        assertEquals("GoonFrosted Light", ThemeConfig.activeTheme);
        assertTrue(ThemeConfig.goonfrostedRenameApplied);
    }

    @Test
    @Order(2)
    void profileSwitchRenamesOnlySavedThemes() throws Exception {
        CONFIG.preload();
        Path oldSave = ConfigManager.PROFILES_DIR.resolve("theme-old-save");
        Files.createDirectories(ConfigManager.PROFILES_DIR.resolve("theme-no-save"));
        Files.createDirectories(oldSave);
        Files.writeString(oldSave.resolve("themes.json"), "{\"activeTheme\":\"GoonGlass Dark\"}");
        ThemeConfig.activeTheme = "GoonGlass Dark";
        try {
            ConfigManager.openProfile("theme-no-save");
            ThemeRegistry.INSTANCE.loadFromConfig();
            assertEquals("GoonGlass Dark", ThemeConfig.activeTheme);

            ConfigManager.openProfile("theme-old-save");
            ThemeRegistry.INSTANCE.loadFromConfig();
            assertEquals("GoonFrosted Dark", ThemeConfig.activeTheme);
        } finally {
            ConfigManager.openProfile("");
        }
    }
}
