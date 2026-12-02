package org.goonclient.goonconfig.api.ui.v1.internal

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.InternalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.keybind.ConfigKeybind
import org.goonclient.goonconfig.api.ui.v1.keybind.GoonConfigKeybind

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
public interface GoonConfigUIKeybindBridge {
    public fun configKeybinds(): List<ConfigKeybind>
}

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
public object KeybindInterop {
    @JvmStatic
    public fun configKeybind(keybind: GoonConfigKeybind, title: String, path: String, modId: String, modTitle: String): ConfigKeybind =
        ConfigKeybind(keybind, title, path, modId, modTitle)
}

@ExperimentalGoonConfigUiApi
private val loadedKeybindBridge: GoonConfigUIKeybindBridge? by lazy {
    loadBridge(GoonConfigUIKeybindBridge::class.java, "config keybinds cannot be listed")
}

@ExperimentalGoonConfigUiApi
internal fun keybindBridge(): GoonConfigUIKeybindBridge? = loadedKeybindBridge
