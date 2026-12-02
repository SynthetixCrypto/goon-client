@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonhitbox.integration

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.screens.Screen
import org.goonclient.goonhitbox.config.ModConfig
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.GoonConfigUI
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigPages

class GoonHitboxModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*>? {
        // Without Mod Menu the GoonConfig compat layer still collects this factory
        // and would register a duplicate entry next to the native config
        if (!FabricLoader.getInstance().isModLoaded("modmenu")) return null
        return ConfigScreenFactory { GoonConfigUI.createScreen(GoonConfigPages.modConfig(ModConfig.id)) as Screen? }
    }
}
