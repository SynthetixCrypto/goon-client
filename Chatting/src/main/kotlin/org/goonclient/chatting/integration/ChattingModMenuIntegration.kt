@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.chatting.integration

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.screens.Screen
import org.goonclient.chatting.config.ChattingConfig
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.GoonConfigUI
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigPages

class ChattingModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*>? {
        // GoonConfig's own compat layer also collects this factory and would register a duplicate entry
        if (!FabricLoader.getInstance().isModLoaded("modmenu")) return null
        return ConfigScreenFactory { GoonConfigUI.createScreen(GoonConfigPages.modConfig(ChattingConfig.id)) as Screen? }
    }
}
