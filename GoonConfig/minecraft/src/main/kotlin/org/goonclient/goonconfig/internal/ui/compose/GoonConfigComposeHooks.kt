package org.goonclient.goonconfig.internal.ui.compose

import org.goonclient.compose.host.ComposeHost
import org.goonclient.compose.host.GameInputLayer
import org.goonclient.compose.host.OverlayRenderer
import org.goonclient.compose.render.RenderContext
import org.goonclient.goonconfig.api.hud.v1.HudManager
import org.goonclient.goonconfig.api.notifications.v1.NotificationsManager
import org.goonclient.goonconfig.api.notifications.v1.NotificationsRenderer
import org.goonclient.goonconfig.api.ui.v1.keybind.KeyModifiers
import org.goonclient.goonconfig.api.ui.v1.platform.HudFrameHooks
import org.goonclient.goonconfig.internal.GoonConfigConfig

//? if = 1.8.9 {
/*import org.goonclient.compose.host.LegacyInputObserver
import org.goonclient.goonconfig.internal.legacy.LegacyInputEvents
*///?}

object GoonConfigComposeHooks {
    fun install() {
        ComposeHost.addGameInput(ToastInput)
        ComposeHost.addGameInput(HudClickInput)
        ComposeHost.addOverlay(Toasts)
        ComposeHost.onFontsChanged { HudManager.invalidate() }
        //? if = 1.8.9
        //ComposeHost.addLegacyInput(LegacyEvents)
    }

    val modifierTapKeys: Set<Int>?
        get() {
            val bind = GoonConfigConfig.goonConfigKeybind
            if (bind.mouseBtns?.isNotEmpty() == true || bind.mods != KeyModifiers.NONE) return null
            return bind.keyCodes?.toSet()
        }

    @JvmField
    val drawHuds: (RenderContext, RenderContext) -> Unit = { stable, volatile ->
        HudManager.render(stable, HudManager.guiScreenWidth, HudManager.guiScreenHeight, volatile)
    }

    private object ToastInput : GameInputLayer {
        override val order: Int get() = GameInputLayer.ABOVE_HUD_LAYERS
        override fun consumeButton(button: Int, pressed: Boolean): Boolean = NotificationsRenderer.consumeMouseButton(button, pressed)
        override fun consumeScroll(x: Double, y: Double): Boolean = NotificationsRenderer.isPointerOverToast()
    }

    private object HudClickInput : GameInputLayer {
        override val order: Int get() = GameInputLayer.BELOW_HUD_LAYERS
        override fun consumeButton(button: Int, pressed: Boolean): Boolean = HudFrameHooks.consumeButton(button, pressed)
    }

    private object Toasts : OverlayRenderer {
        override val visible: Boolean get() = NotificationsManager.count > 0
        override fun prepare(guiWidth: Float, guiHeight: Float): Boolean = NotificationsRenderer.prepare(guiWidth, guiHeight)
        override fun draw(ctx: RenderContext) = NotificationsRenderer.draw(ctx)
    }

    //? if = 1.8.9 {
    /*private object LegacyEvents : LegacyInputObserver {
        override fun onDrainedMouse(): Boolean = LegacyInputEvents.postMouse()
        override fun onDrainedKeyboard() = LegacyInputEvents.postKeyboard()
    }
    *///?}
}
