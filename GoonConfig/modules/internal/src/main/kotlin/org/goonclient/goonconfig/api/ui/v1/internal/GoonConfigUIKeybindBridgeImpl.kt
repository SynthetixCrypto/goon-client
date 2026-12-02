package org.goonclient.goonconfig.api.ui.v1.internal

import org.goonclient.goonconfig.api.ui.v1.keybind.ConfigKeybind
import org.goonclient.goonconfig.api.ui.v1.keybind.GoonConfigKeybind
import org.goonclient.goonconfig.internal.ui.components.asRenderText
import org.goonclient.goonconfig.internal.ui.components.localizedTitle
import org.goonclient.goonconfig.internal.ui.keybind.collectAllKeybindGroups

class GoonConfigUIKeybindBridgeImpl : GoonConfigUIKeybindBridge {
    override fun configKeybinds(): List<ConfigKeybind> = collectAllKeybindGroups().flatMap { group ->
        val modTitle = group.modTitle.asRenderText()
        group.entries.mapNotNull { entry ->
            val keybind = entry.prop.get() as? GoonConfigKeybind ?: return@mapNotNull null
            val title = entry.prop.localizedTitle().asRenderText().ifBlank { entry.path }
            KeybindInterop.configKeybind(keybind, title, entry.path, group.modId, modTitle)
        }
    }
}
