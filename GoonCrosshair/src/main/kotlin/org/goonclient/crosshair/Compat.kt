@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.crosshair

import net.fabricmc.loader.api.FabricLoader
import org.goonclient.crosshair.config.ModConfig
import org.goonclient.crosshair.render.CrosshairRenderer
import org.goonclient.goonconfig.api.notifications.v1.NotificationType
import org.goonclient.goonconfig.api.notifications.v1.Notifications
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.ModToggles
import java.lang.reflect.Field

object Compat {

    private val conflicting = installed("dynamiccrosshair" to "Dynamic Crosshair", "custom-crosshair-mod" to "Custom Crosshair Mod")

    private val replaced = installed("centered-crosshair" to "Centered Crosshair", "crosshairtweaks" to "Crosshair Tweaks", "entitycrosshair" to "Entity Crosshair")

    private val addonsConfig: Class<*>? =
        if (FabricLoader.getInstance().isModLoaded("crosshairaddons")) {
            ADDONS_CONFIG_CLASSES.firstNotNullOfOrNull { runCatching { Class.forName(it) }.getOrNull() }
                .also { if (it == null) GoonCrosshair.LOGGER.warn("Couldn't find Crosshair Addons' config in {}", ADDONS_CONFIG_CLASSES) }
        } else {
            null
        }

    private val addonsElytraFlags: List<Field>? = addonsConfig?.let { config ->
        runCatching { listOf("modEnabled", "elytraAddonEnabled").map(config::getField) }
            .onFailure { GoonCrosshair.LOGGER.warn("Couldn't read Crosshair Addons' config", it) }.getOrNull()
    }

    private val addonsThirdPerson: Field? = addonsConfig?.let { runCatching { it.getField("showInThirdPerson") }.getOrNull() }

    @JvmField
    val forcedOff = conflicting.isNotEmpty()

    val forcedOffReason = "Turned off because ${conflicting.joinToString(" and ")} is installed. Remove it to use ${GoonCrosshair.NAME}."

    private val replacedNotice = "${GoonCrosshair.NAME} replaces ${replaced.joinToString(" and ")}. Their crosshair options are ignored while it's enabled."

    @JvmStatic
    fun overriding(): Boolean = !forcedOff && ModConfig.enabled

    init {
        if (FabricLoader.getInstance().isModLoaded("entitycrosshair")) {
            ModToggles.registerReadOnly(
                "entitycrosshair",
                { !overriding() },
                { if (overriding()) "Turned off while ${GoonCrosshair.NAME} is enabled." else null },
            )
        }
    }

    val addonsInstalled = addonsElytraFlags != null

    val addonsElytra: Boolean
        get() = addonsElytraFlags?.all { it.getBoolean(null) } == true &&
            (CrosshairRenderer.firstPerson() || addonsThirdPerson?.getBoolean(null) == true)

    fun tick() {
        if (forcedOff) {
            Notifications.sendOnce(FORCED_OFF_NOTICE, GoonCrosshair.NAME, forcedOffReason, NotificationType.ERROR)
        } else if (replaced.isNotEmpty() && ModConfig.enabled) {
            Notifications.sendOnce(REPLACED_NOTICE, GoonCrosshair.NAME, replacedNotice)
        }
    }

    private fun installed(vararg mods: Pair<String, String>): List<String> =
        mods.filter { FabricLoader.getInstance().isModLoaded(it.first) }.map { it.second }
}

private const val FORCED_OFF_NOTICE = "gooncrosshair:forced-off"
private const val REPLACED_NOTICE = "gooncrosshair:replaced"
private val ADDONS_CONFIG_CLASSES = listOf("walksy.crosshairaddons.config.CrosshairAddonsConfig", "walksy.crosshairaddons.config.Config")
