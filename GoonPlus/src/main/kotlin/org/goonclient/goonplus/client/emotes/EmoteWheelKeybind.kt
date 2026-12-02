@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.emotes

import net.minecraft.client.Minecraft
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindManager
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.gui.EmoteWheelOverlay
import org.goonclient.goonplus.client.gui.WheelOverlay
import org.goonclient.goonplus.client.utils.ClientPlatform

object EmoteWheelKeybind {
    @Volatile
    private var held = false

    fun isHeld(): Boolean = held

    fun onKeybindState(pressed: Boolean) {
        held = pressed
        if (!pressed || WheelOverlay.isOpen) return
        if (Minecraft.getInstance().player == null || ClientPlatform.currentScreen() != null) return
        EmoteWheelOverlay.open()
    }

    fun isBound(): Boolean = GoonPlusConfig.emoteWheelKeybind.isBound

    fun conflictingKeybindNames(): List<String> {
        val wheel = GoonPlusConfig.emoteWheelKeybind
        if (!wheel.isBound) return emptyList()
        return runCatching {
            KeybindManager.configKeybinds().asSequence()
                .mapNotNull { entry ->
                    if (entry.keybind === wheel || !wheel.conflictsWith(entry.keybind)) return@mapNotNull null
                    entry.title
                }
                .distinct()
                .toList()
        }.getOrDefault(emptyList())
    }
}
