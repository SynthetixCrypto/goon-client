package org.goonclient.goonconfig.api.ui.v1.keybind

import org.goonclient.goonconfig.api.platform.v1.Platform
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

public class BindNotInScreen(
    keyCodes: IntArray?,
    mouseBtns: IntArray?,
    mods: Byte,
    durationNanos: Long,
    action: (Boolean) -> Boolean,
) : GoonConfigKeybind(keyCodes, mouseBtns, mods, durationNanos, action) {
    override fun test(downKeys: Set<Int>, downMouse: Set<Int>, currentMods: Byte): Boolean {
        return super.test(downKeys, downMouse, currentMods) && Platform.screen().current<Any?>() == null
    }

    @OptIn(ExperimentalGoonConfigUiApi::class)
    override fun copyWith(keyCodes: IntArray?, mouseBtns: IntArray?, mods: Byte): GoonConfigKeybind =
        BindNotInScreen(keyCodes, mouseBtns, mods, durationNanos, action).also {
            it.name = name
            it.category = category
            it.defaultKeybind = defaultKeybind
            it.firesWhileTyping = firesWhileTyping
            it.mirrorToVanilla = mirrorToVanilla
        }
}
