package org.goonclient.goonconfig.internal.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.ui.v1.ModToggles
import org.goonclient.goonconfig.api.ui.v1.components.ControlStyle
import org.goonclient.goonconfig.api.ui.v1.components.EmptyState
import org.goonclient.goonconfig.api.ui.v1.components.TextButton
import org.goonclient.goonconfig.internal.ui.api.ConfigRegistry
import org.goonclient.goonconfig.internal.ui.api.PropertyModToggle
import org.goonclient.goonconfig.internal.ui.components.translated
import org.goonclient.goonconfig.internal.ui.navigation.graph.ModConfigRoute
import org.goonclient.goonconfig.internal.ui.search.submenuTrail
import java.util.function.Predicate

private val LOGGER = LogManager.getLogger("Goon Config/UI")

@Composable
fun ModConfig(id: String, initialCategory: String? = null, submenu: String? = null) {
    val revision = ConfigRegistry.revision
    val config = ConfigRegistry.findById(id)
    val tree = ConfigRegistry.findTree(id)

    val externalOpen = config?.onOpen

    when {
        config == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyState(
                translated("goonconfig.modconfig.unknown", "Mod not found"),
                icon = "alert-circle",
                text = translated("goonconfig.modconfig.unknown.text", "No mod with the id %s is loaded.", id),
            )
        }
        tree?.getMetadata<Boolean>("ui_only") == true && externalOpen != null -> Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            EmptyState(
                translated("goonconfig.modconfig.external", "This mod opens its own settings screen."),
                icon = "external-link",
                action = {
                    TextButton(
                        translated("goonconfig.modconfig.external.open", "Open settings"),
                        "external-link",
                        externalOpen,
                        style = ControlStyle.Primary,
                    )
                },
            )
        }
        tree == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyState(
                translated("goonconfig.modconfig.own", "This mod manages its own configuration."),
                icon = "settings",
            )
        }
        else -> {
            val toggleRevision = ModToggles.revision
            val toggle = remember(id, toggleRevision) { config.toggle }
            val ownSwitch = (toggle as? PropertyModToggle)?.property
            var ownSwitchFlips by remember(System.identityHashCode(ownSwitch)) { mutableIntStateOf(0) }
            DisposableEffect(System.identityHashCode(ownSwitch)) {
                val listener = Predicate<Boolean> { ownSwitchFlips++; false }
                ownSwitch?.addCallback(listener)
                onDispose { ownSwitch?.removeCallback(listener) }
            }
            var locked by remember(toggle, ownSwitchFlips) { mutableStateOf(toggle?.isEnabled() == false) }
            LaunchedEffect(toggle, ownSwitchFlips) {
                while (toggle != null) {
                    locked = toggle.isEnabled() == false
                    delay(250)
                }
            }

            // switching a mod can swap the values of its options so the page is rebuilt afterwards
            key(revision, tree) {
                val trail = remember(tree, submenu) {
                    submenu?.let(tree::submenuTrail).also {
                        if (submenu != null && it == null) LOGGER.warn("Config {} has no submenu {}", id, submenu)
                    }
                }
                val path = submenu.takeIf { trail != null }
                ConfigScreen(
                    trail?.last() ?: tree,
                    initialCategory,
                    pageKey = ModConfigRoute(id, submenu = path).pageKey,
                    locked = locked,
                    lockExempt = ownSwitch,
                    configId = id,
                    submenu = path,
                )
            }
        }
    }
}
