package org.goonclient.goonconfig.internal.ui.keybind

import org.goonclient.goonconfig.internal.ui.api.CollapseStore

object KeybindGroupCollapseStore : CollapseStore("keybind-collapsed", "keybind groups") {
    override fun defaultCollapsed(id: String) = id.startsWith("minecraft-keybinds.")
}
