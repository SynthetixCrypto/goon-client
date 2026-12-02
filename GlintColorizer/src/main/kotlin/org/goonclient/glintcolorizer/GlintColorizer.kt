package org.goonclient.glintcolorizer

import net.fabricmc.api.ClientModInitializer
import net.ornithemc.osl.lifecycle.api.client.MinecraftClientEvents

import org.goonclient.glintcolorizer.command.GlintCommand
import org.goonclient.glintcolorizer.config.GlintConfig
import org.goonclient.goonconfig.api.commands.v1.CommandManager

object GlintColorizer : ClientModInitializer {
    const val NAME: String = "@MOD_NAME@"
    const val VERSION: String = "@MOD_VERSION@"
    const val ID: String = "@MOD_ID@"

    override fun onInitializeClient() {
        CommandManager.register(GlintCommand())
        MinecraftClientEvents.READY.register() { context: Any -> GlintConfig.preload() }
    }
}
