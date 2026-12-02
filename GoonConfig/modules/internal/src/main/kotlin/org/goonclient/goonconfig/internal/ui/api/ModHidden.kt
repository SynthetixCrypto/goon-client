package org.goonclient.goonconfig.internal.ui.api

object ModHidden : ModIdStore("hidden-mods") {
    fun isHidden(id: String): Boolean = id in this
}
