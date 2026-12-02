package org.goonclient.goonconfig.api.ui.v1.internal

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.InternalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
public interface GoonConfigUIGlassBridge {
    @Composable
    public fun glassHover(modifier: Modifier, shape: Shape, pull: Dp): Modifier

    @Composable
    public fun liquidGlass(modifier: Modifier, shape: Shape): Modifier

    public fun animatedFrame(modifier: Modifier, shape: Shape, fill: () -> Color, accentAlpha: () -> Float, border: () -> Color): Modifier

    @Composable
    public fun liquidGlass(modifier: Modifier, shape: Shape, frosted: Boolean): Modifier

    @Composable
    public fun backdropBlur(modifier: Modifier, shape: Shape): Modifier

    @Composable
    public fun hoverGlow(modifier: Modifier, shape: Shape): Modifier

    @Composable
    public fun liquidGlass(modifier: Modifier, shape: Shape, frosted: Boolean, alpha: () -> Float): Modifier

    public fun wheelScroll(modifier: Modifier, state: ScrollableState, orientation: Orientation): Modifier

    @Composable
    public fun ProvideThemeVariant(dark: Boolean, keepAccent: Boolean, content: @Composable () -> Unit)
}

@ExperimentalGoonConfigUiApi
private val loadedGlassBridge: GoonConfigUIGlassBridge? by lazy {
    loadBridge(GoonConfigUIGlassBridge::class.java, "kit controls draw without the shell's glass")
}

@ExperimentalGoonConfigUiApi
internal fun glassBridge(): GoonConfigUIGlassBridge? = loadedGlassBridge
