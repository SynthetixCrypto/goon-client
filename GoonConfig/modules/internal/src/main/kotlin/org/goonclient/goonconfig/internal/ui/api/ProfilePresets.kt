package org.goonclient.goonconfig.internal.ui.api

import org.goonclient.goonconfig.api.config.v1.ConfigManager
import org.goonclient.goonconfig.api.platform.v1.Platform
import org.goonclient.goonconfig.internal.ui.components.translated
import org.goonclient.goonconfig.internal.ui.hud.HudModCardData
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit

/**
 * Ready-made starting points for common ways to play
 *
 * Applying one copies the active profile into a new one (so keybinds and tweaks come along) and then switches Goon
 * Client's own modules on or off for that playstyle. Other mods, and modules a preset does not name, are left as they
 * were
 */
enum class ProfilePreset(
    private val title: String,
    val icon: String,
    private val description: String,
    private val on: Set<String>,
    private val off: Set<String>,
) {
    PvP(
        "PvP", "combat", "Hitboxes, crosshair, hit colour and 1.7 animations on; menu blur off",
        on = setOf("gooncrosshair", "goonhitbox", "damagetint", "overflowanimations", "overflowparticles", "goonnametag", "behindyouv3", "evergreenhud", "vanillahud", "chatting", "chattweaks"),
        off = setOf("goonblur", "colorsaturation"),
    ),
    Survival(
        "Survival", "qol", "Crosshair, HUDs, chat and quality of life on; combat extras off",
        on = setOf("gooncrosshair", "damagetint", "goonnametag", "behindyouv3", "evergreenhud", "vanillahud", "chatting", "chattweaks", "goonblur"),
        off = setOf("goonhitbox", "overflowanimations", "overflowparticles"),
    ),
    Performance(
        "Performance", "settings", "Visual extras off for the most FPS",
        on = setOf("crashpatch", "vanillahud"),
        off = setOf("goonblur", "overflowanimations", "overflowparticles", "colorsaturation", "damagetint", "behindyouv3"),
    ),
    Clean(
        "Clean", "hud", "Close to vanilla: only chat and crash fixes on",
        on = setOf("chatting", "crashpatch"),
        off = setOf("gooncrosshair", "goonhitbox", "damagetint", "overflowanimations", "overflowparticles", "goonblur", "colorsaturation", "goonnametag", "evergreenhud", "behindyouv3"),
    ),
    ;

    val label: String get() = translated("goonconfig.profiles.preset.${name.lowercase()}", title)
    val text: String get() = translated("goonconfig.profiles.preset.${name.lowercase()}.description", description)

    /** Whether the module with this card id should be on, or null when this preset leaves it alone */
    fun wants(cardId: String): Boolean? {
        val mod = ClientModules.modId(cardId) ?: return null
        return when (mod) {
            in on -> true
            in off -> false
            else -> null
        }
    }

    /**
     * Creates and opens the profile for this preset; call off the UI thread, as profile operations wait on it
     *
     * @return the new profile's name
     */
    fun apply(): String {
        val existing = ConfigManager.profiles().mapTo(HashSet()) { it.lowercase() }
        val name = generateSequence(1) { it + 1 }
            .map { if (it == 1) label else "$label $it" }
            .first { it.lowercase() !in existing }
        ConfigManager.cloneProfile(ConfigManager.activeProfile(), name)
        ConfigManager.openProfile(name)
        ConfigManager.setProfileIcon(name, icon)
        onUiThread {
            for (card in ConfigRegistry.modCardConfigs) {
                // HUD cards follow their mod, and a mod that has to be set up first is not switched on behind the player's back
                if (card is HudModCardData) continue
                val toggle = card.toggle ?: continue
                val want = wants(card.id) ?: continue
                if (want && toggle.needsSetup()) continue
                if (runCatching { toggle.isEnabled() }.getOrNull() != want) toggle.setEnabled(want)
            }
        }
        return name
    }
}

private fun onUiThread(block: () -> Unit) {
    val done = CompletableFuture<Unit>()
    Platform.screen().runOnUiThread {
        try {
            block()
            done.complete(Unit)
        } catch (failure: Throwable) {
            done.completeExceptionally(failure)
        }
    }
    try {
        done.get(30, TimeUnit.SECONDS)
    } catch (failure: ExecutionException) {
        throw failure.cause ?: failure
    }
}
