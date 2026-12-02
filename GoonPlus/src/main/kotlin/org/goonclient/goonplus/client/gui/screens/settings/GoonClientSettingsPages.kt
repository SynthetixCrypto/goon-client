@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
//? if > 1.8.9 {
import net.minecraft.client.gui.screens.Screen
//?} else {
/*import net.minecraft.client.gui.screen.Screen
*///?}
import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.config.v1.ConfigManager
import org.goonclient.goonconfig.api.config.v1.Property
import org.goonclient.goonconfig.api.config.v1.Tree
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.GoonConfigUI
import org.goonclient.goonconfig.api.ui.v1.components.ControlSize
import org.goonclient.goonconfig.api.ui.v1.components.ControlStyle
import org.goonclient.goonconfig.api.ui.v1.components.EmptyState
import org.goonclient.goonconfig.api.ui.v1.components.SearchField
import org.goonclient.goonconfig.api.ui.v1.components.TextButton
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigDestination
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigPages
import org.goonclient.goonconfig.internal.ui.api.ConfigRegistry
import org.goonclient.goonconfig.internal.ui.components.localizedString
import org.goonclient.goonconfig.internal.ui.screens.ConfigScreen
import org.goonclient.goonconfig.internal.ui.shell.LocalShell
import org.goonclient.goonconfig.internal.ui.shell.ShellController
import java.util.concurrent.Executors

private val GoonClientGutter = 25.dp
private val GoonClientSearchWidth = 200.dp
private const val GOONCLIENT_ENTRY_PREFIX = "goonclient:config:"
private const val GOONCLIENT_FOCUS = "goonclient:option:"

internal object GoonClientSettingsPages : SettingsEntryProvider {
    private val logger = LogManager.getLogger("GoonPlus/GoonClientSettings")
    private val shell = ShellController()
    private val saver = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "GoonPlus-GoonClientSettingsSave").apply { isDaemon = true }
    }

    fun register() = SettingsPages.register(this)

    override fun entries(): List<SettingsEntry> {
        var previous = "goonclient:mods"
        return GoonClientConfigs.entries().map { entry ->
            val placement = SettingsPlacement.After(previous)
            previous = entry.id
            SettingsEntry(entry.id, entry.label, entry.icon, SettingsOwner.GoonClient, SettingsGroup.GoonClient, placement)
        }
    }

    override fun search(entry: SettingsEntry, parent: () -> Screen?): List<SettingsSearchItem> {
        val tree = tree(entry.id.removePrefix(GOONCLIENT_ENTRY_PREFIX)) ?: return emptyList()
        val out = mutableListOf<SettingsSearchItem>()
        tree.onAllProps { _, prop ->
            if (prop.display == Property.Display.HIDDEN || prop.getMetadata<Any?>("keybindsPageOnly") == true) return@onAllProps
            if (prop.title == null && prop.getMetadata<String>("titleKey").isNullOrBlank()) return@onAllProps
            val title = localizedString(prop.getMetadata("titleKey"), prop.title).trim()
            if (title.isEmpty()) return@onAllProps
            val description = if (prop.description == null && prop.getMetadata<String>("descriptionKey").isNullOrBlank()) {
                null
            } else {
                localizedString(prop.getMetadata("descriptionKey"), prop.description)
            }
            out += SettingsSearchItem(title, description, null, GOONCLIENT_FOCUS + prop.id, title)
        }
        return out
    }

    @Composable
    override fun Page(entry: SettingsEntry, parent: () -> Screen?) {
        val id = entry.id.removePrefix(GOONCLIENT_ENTRY_PREFIX)
        val revision = ConfigRegistry.revision
        val tree = remember(id, revision) { tree(id) }
        val focus = LocalSettingsFocus.current
        DisposableEffect(id) {
            shell.search.clear()
            onDispose {
                shell.search.clear()
                save(id)
            }
        }
        LaunchedEffect(focus) {
            snapshotFlow { focus.key }.collect { focus.take(GOONCLIENT_FOCUS)?.let { shell.search.update(it) } }
        }
        CompositionLocalProvider(LocalShell provides shell, LocalSettingsOwner provides SettingsOwner.GoonClient) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                GoonClientHeader(entry.label, searchable = tree != null)
                Box(Modifier.fillMaxWidth().weight(1f)) {
                    if (tree == null) {
                        GoonClientMissing(id)
                    } else {
                        key(revision, tree) { ConfigScreen(tree, pageKey = "goonplus-settings/$id", configId = id) }
                    }
                }
            }
        }
    }

    @Composable
    private fun GoonClientHeader(title: String, searchable: Boolean) {
        SettingsPageHeader(
            title,
            "Changes apply as you make them.",
            Modifier.padding(horizontal = GoonClientGutter),
            owner = SettingsOwner.GoonClient,
        ) {
            if (searchable) {
                SearchField(
                    shell.search.query,
                    { shell.search.update(it) },
                    Modifier.width(GoonClientSearchWidth),
                    placeholder = "Search",
                    size = ControlSize.Regular,
                )
            }
        }
    }

    @Composable
    private fun GoonClientMissing(id: String) {
        EmptyState(
            "These settings are not loaded",
            Modifier.fillMaxSize(),
            icon = "settings",
            text = "They may still be loading, or open in GoonConfig instead.",
            action = {
                TextButton(
                    "Open in GoonConfig",
                    { GoonConfigUI.open(GoonConfigDestination.ModConfig(GoonConfigPages.modConfig(id))) },
                    style = ControlStyle.Primary,
                    size = ControlSize.Large,
                )
            },
        )
    }

    private fun tree(id: String): Tree? =
        runCatching { ConfigRegistry.findTree(id) }.getOrNull()
            ?: runCatching { ConfigManager.active().trees().firstOrNull { it.id == id } }.getOrNull()

    private fun save(id: String) {
        saver.execute {
            runCatching {
                val manager = ConfigManager.active()
                val tree = manager.trees().firstOrNull { it.id == id }
                if (tree != null) manager.save(tree) else manager.save(id)
            }.onFailure { logger.error("Failed to save {}", id, it) }
        }
    }
}
