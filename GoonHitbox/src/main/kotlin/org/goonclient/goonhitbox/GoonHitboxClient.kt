package org.goonclient.goonhitbox

import net.fabricmc.api.ClientModInitializer
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindManager
import org.goonclient.goonhitbox.config.ModConfig

object GoonHitboxClient : ClientModInitializer {

    override fun onInitializeClient() {
        ModConfig.preload()
        KeybindManager.register(ModConfig.toggleKeybind)
    }
}
