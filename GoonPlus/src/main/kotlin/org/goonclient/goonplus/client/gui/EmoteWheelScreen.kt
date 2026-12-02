@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.PageDots
import org.goonclient.goonconfig.api.ui.v1.components.RadialMenuItem
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.cosmetics.CosmeticCatalog
import org.goonclient.goonplus.client.cosmetics.CosmeticService
import org.goonclient.goonplus.client.emotes.EmoteWheelKeybind
import org.goonclient.goonplus.client.emotes.EmoteWheels

private const val EMOTE_ICON = "assets/goonplus/mainmenu/play-circle.svg"
private const val PIXEL_EMOTE_ICON = "/assets/goonconfig/ico/minecraft/star.svg"
private const val EMPTY_ICON = "assets/goonplus/mainmenu/plus.svg"

object EmoteWheelOverlay {
    private val logger = LogManager.getLogger("goonplus/emote-wheel")

    fun open(): Boolean = WheelOverlay.open(
        WheelSession(
            held = EmoteWheelKeybind::isHeld,
            onPick = ::play,
            onScroll = { step -> EmoteWheels.cycle(step) },
            content = { session -> EmoteWheelContent(session) },
        ),
    )

    private fun play(slot: Int) {
        val emoteId = EmoteWheels.slots(EmoteWheels.activeIndex).getOrNull(slot) ?: return
        GoonPlusClient.SCOPE.launch {
            CosmeticService.playEmote(emoteId).onFailure { logger.error("Failed to play emote {}", emoteId, it) }
        }
    }
}

@Composable
private fun EmoteWheelContent(session: WheelSession) {
    val wheelIndex = EmoteWheels.activeIndex
    val wheelCount = EmoteWheels.wheelCount
    val slotIds = remember(wheelIndex, wheelCount) { EmoteWheels.slots(wheelIndex) }
    val emoteIcon = if (isMinecraftTheme) PIXEL_EMOTE_ICON else EMOTE_ICON
    val entries = remember(slotIds, emoteIcon) {
        slotIds.map { id ->
            val definition = id?.let(CosmeticCatalog::getEmoteDefinition)
            if (definition == null) {
                RadialMenuItem(label = "Empty", icon = EMPTY_ICON, enabled = false)
            } else {
                RadialMenuItem(label = definition.name, icon = emoteIcon, detail = "Release to play")
            }
        }
    }
    val empty = entries.none { it.enabled }
    val title = if (empty) "No emotes yet" else "Emotes"
    val subtitle = when {
        empty -> null
        wheelCount > 1 -> "Wheel ${wheelIndex + 1} of $wheelCount · Scroll for more"
        else -> null
    }
    HudRadialMenu(
        items = entries,
        session = session,
        title = title,
        subtitle = subtitle,
        below = if (wheelCount > 1) {
            { PageDots(wheelCount, wheelIndex, framed = true, glass = liquidGlassTheme && hudBackdropGlass) }
        } else {
            null
        },
    )
}
