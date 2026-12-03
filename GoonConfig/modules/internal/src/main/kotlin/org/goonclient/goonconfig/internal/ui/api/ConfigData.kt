package org.goonclient.goonconfig.internal.ui.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.toggle.v1.ModToggle
import org.goonclient.goonconfig.api.ui.v1.ModToggles

enum class ConfigSource {
    OC,
    Command,
    Compat;
}

interface ConfigData {
    val id: String
    val title: Any
    val icon: String?
    val authors: String? get() = null
    val credits: String? get() = null
    val version: String? get() = null
    val description: String? get() = null
    val source: ConfigSource
    val category: Config.Category
    val onOpen: (() -> Unit)? get() = null

    val toggle: ModToggle? get() = ModToggles.toggleFor(id)

    /** Whether this is one of Goon Client's own modules rather than another mod's settings */
    val clientModule: Boolean get() = ClientModules.isClientModule(id)

    val preview: (@Composable (Modifier) -> Unit)? get() = null
}
