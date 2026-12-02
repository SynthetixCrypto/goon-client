@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonconfig.api.ui.v1.platform

import androidx.compose.runtime.Composable
import org.goonclient.compose.host.ComposeOptions
import org.goonclient.compose.host.SceneKind
import org.goonclient.compose.host.WheelHandler
import org.goonclient.compose.minecraft.hud.HudLayer
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.a11y.A11y
import org.goonclient.goonconfig.api.ui.v1.a11y.Motion
import org.goonclient.goonconfig.api.ui.v1.components.ContextMenuRoot
import org.goonclient.goonconfig.api.ui.v1.components.FeedbackHosts
import org.goonclient.goonconfig.api.ui.v1.components.ProvideGoonConfigTextContextMenu
import org.goonclient.goonconfig.api.ui.v1.components.WithoutFeedbackHosts
import org.goonclient.goonconfig.api.ui.v1.components.releaseFeedback
import org.goonclient.goonconfig.api.ui.v1.theme.ProvideGoonConfigTheme
import org.goonclient.goonconfig.internal.ui.components.AnimationsMotionScale
import org.goonclient.goonconfig.internal.ui.components.WheelGlideRouter
import org.goonclient.goonconfig.internal.ui.compose.impls.GoonConfigUIScreen
import org.goonclient.goonconfig.internal.ui.keybind.KeybindRecordingBus

object GoonConfigComposeOptions : ComposeOptions() {
    override val animationScale: Float get() = AnimationsMotionScale.scaleFactor

    override val reducedMotion: Boolean get() = Motion.reduced

    @Composable
    override fun Decorate(owner: Any, content: @Composable () -> Unit) {
        if (owner is HudLayer) {
            WithoutFeedbackHosts { ProvideGoonConfigTheme { content() } }
        } else {
            ProvideGoonConfigTextContextMenu { ContextMenuRoot { FeedbackHosts(owner) { content() } } }
        }
    }

    override fun onSceneCreated(owner: Any, kind: SceneKind) {
        if (kind == SceneKind.HudLayer) GoonConfigUIScreen.stopWarmUp()
    }

    override fun onInputKind(owner: Any, keyboard: Boolean) = A11y.reportInput(keyboard)

    override fun onRemoved(owner: Any) = releaseFeedback(owner)

    override val isCapturingInput: Boolean get() = KeybindRecordingBus.isRecording

    override fun consumeEscape(owner: Any): Boolean = KeybindRecordingBus.consumeEscape()

    override fun consumeMouse(owner: Any, button: Int, pressed: Boolean): Boolean = KeybindRecordingBus.consumeMouse(button, pressed)

    override fun createWheelHandler(kind: SceneKind): WheelHandler = WheelGlideRouter()
}
