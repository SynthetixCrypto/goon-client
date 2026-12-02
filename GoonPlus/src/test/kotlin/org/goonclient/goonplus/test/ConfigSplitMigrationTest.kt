package org.goonclient.goonplus.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.goonclient.goonconfig.api.config.v1.ConfigManager
import org.goonclient.goonplus.GoonPlusConstants
import org.goonclient.goonplus.client.MainMenuChoice
import org.goonclient.goonplus.client.MainMenuFpsLimitMode
import org.goonclient.goonplus.client.GoonPlusCosmeticsConfig
import org.goonclient.goonplus.client.GoonPlusLobbyConfig
import org.goonclient.goonplus.client.GoonPlusMainMenuConfig
import org.goonclient.goonplus.client.lobby.LobbyTime
import java.nio.file.Files

class ConfigSplitMigrationTest {

    private companion object {
        val LEGACY_CONFIG = """
            {
                "useVanillaMainMenu": true,
                "hideMainMenuSocial": true,
                "hideMainMenuQuickplay": true,
                "mainMenuFpsLimitMode": {
                    "class": "org.goonclient.goonplus.client.MainMenuFpsLimitMode",
                    "value": "CUSTOM"
                },
                "lobbyTime": "not a time at all",
                "mainMenuFpsLimit": 120,
                "panoramaInAllMenus": false,
                "customPanorama": false,
                "hideHeadCosmeticsWithHelmet": true,
                "hideFeetCosmeticsWithBoots": false,
                "showChatEmoji": false
            }
        """.trimIndent()

        @JvmStatic
        @BeforeAll
        fun migrate() {
            val folder = ConfigManager.active().folder
            Files.createDirectories(folder)
            Files.write(folder.resolve("${GoonPlusConstants.ID}.json"), LEGACY_CONFIG.toByteArray())
            Files.deleteIfExists(folder.resolve("${GoonPlusConstants.ID}-mainmenu.json"))
            Files.deleteIfExists(folder.resolve("${GoonPlusConstants.ID}-cosmetics.json"))
            Files.deleteIfExists(folder.resolve("${GoonPlusConstants.ID}-lobby.json"))

            GoonPlusMainMenuConfig.preload()
            GoonPlusCosmeticsConfig.preload()
        }
    }

    @Test
    fun `main menu options are carried over`() {
        assertEquals(MainMenuChoice.LOBBY, GoonPlusMainMenuConfig.mainMenu)
        assertTrue(GoonPlusMainMenuConfig.hideMainMenuSocial)
        assertTrue(GoonPlusMainMenuConfig.hideMainMenuQuickplay)
        assertEquals(MainMenuFpsLimitMode.CUSTOM, GoonPlusMainMenuConfig.mainMenuFpsLimitMode)
        assertEquals(120, GoonPlusMainMenuConfig.mainMenuFpsLimit)
        assertFalse(GoonPlusMainMenuConfig.panoramaInAllMenus)
        assertFalse(GoonPlusMainMenuConfig.customPanorama)
    }

    @Test
    fun `cosmetics options are carried over`() {
        assertTrue(GoonPlusCosmeticsConfig.hideHeadCosmeticsWithHelmet)
        assertFalse(GoonPlusCosmeticsConfig.hideFeetCosmeticsWithBoots)
    }

    @Test
    fun `options missing from the legacy config keep their default`() {
        assertFalse(GoonPlusMainMenuConfig.hideMainMenuRealms)
        assertFalse(GoonPlusMainMenuConfig.hideMainMenuModButtons)
    }

    /** One value the split config cannot read must not cost the options copied after it. */
    @Test
    fun `an unreadable value does not abort the rest of the migration`() {
        assertEquals(LobbyTime.CAPTURED, GoonPlusLobbyConfig.lobbyTime)
        assertFalse(GoonPlusMainMenuConfig.panoramaInAllMenus)
    }

    @Test
    fun `the migration only runs once`() {
        assertTrue(GoonPlusMainMenuConfig.migratedFromLegacyConfig)
        assertTrue(GoonPlusCosmeticsConfig.migratedFromLegacyConfig)

        val folder = ConfigManager.active().folder
        assertTrue(Files.exists(folder.resolve("${GoonPlusConstants.ID}-mainmenu.json")))
        assertTrue(Files.exists(folder.resolve("${GoonPlusConstants.ID}-cosmetics.json")))
    }
}
