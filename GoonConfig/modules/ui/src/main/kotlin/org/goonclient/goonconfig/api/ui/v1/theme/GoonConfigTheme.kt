@file:OptIn(ExperimentalVersionOverloading::class)

package org.goonclient.goonconfig.api.ui.v1.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.ContextMenuRoot
import org.goonclient.goonconfig.api.ui.v1.components.FeedbackHosts
import org.goonclient.goonconfig.api.ui.v1.components.ProvideGoonConfigTextContextMenu
import org.goonclient.goonconfig.api.ui.v1.internal.componentsBridge
import java.util.concurrent.ConcurrentHashMap

@ExperimentalGoonConfigUiApi
public object GoonConfigTheme {
    @JvmStatic
    public val GOONFROSTED_DARK: GoonConfigUITheme by lazy { componentsBridge().goonfrostedDark() }

    @JvmStatic
    public val GOONFROSTED_LIGHT: GoonConfigUITheme by lazy { componentsBridge().goonfrostedLight() }

    @JvmStatic
    public val GLASS_DARK: GoonConfigUITheme by lazy { componentsBridge().glassDark() }

    @JvmStatic
    public val GLASS_LIGHT: GoonConfigUITheme by lazy { componentsBridge().glassLight() }

    @JvmStatic
    @Deprecated("Renamed to Goon", ReplaceWith("GoonConfigTheme.GOONFROSTED_DARK"))
    public val POLY_GLASS_DARK: GoonConfigUITheme get() = GOONFROSTED_DARK

    @JvmStatic
    @Deprecated("Renamed to Goon", ReplaceWith("GoonConfigTheme.GOONFROSTED_LIGHT"))
    public val POLY_GLASS_LIGHT: GoonConfigUITheme get() = GOONFROSTED_LIGHT

    @JvmStatic
    public val MINECRAFT_DARK: GoonConfigUITheme by lazy { componentsBridge().minecraftDark() }

    @JvmStatic
    public val MINECRAFT_LIGHT: GoonConfigUITheme by lazy { componentsBridge().minecraftLight() }

    public val current: GoonConfigUITheme
        @Composable get() = componentsBridge().currentTheme()

    public val typography: GoonConfigTypography
        @Composable get() = current.typography

    public val shapes: GoonConfigShapes
        @Composable get() = current.shapes

    public val spacing: GoonConfigSpacing
        @Composable get() = current.spacing

    public val accent: Color
        @Composable get() = componentsBridge().accent()

    @JvmStatic
    public val active: GoonConfigUITheme?
        get() = componentsBridge().activeTheme()

    @JvmStatic
    public fun builtIn(): List<GoonConfigUITheme> = listOf(
        GOONFROSTED_DARK, GOONFROSTED_LIGHT,
        GLASS_DARK, GLASS_LIGHT,
        MINECRAFT_DARK, MINECRAFT_LIGHT,
    )

    @JvmStatic
    public fun activate(theme: GoonConfigUITheme) {
        componentsBridge().activateTheme(theme)
    }

    @JvmStatic
    public fun ensureLoaded() {
        componentsBridge().ensureThemeLoaded()
    }

    @Composable
    public fun shape(radius: Dp): Shape = componentsBridge().themeShape(radius)

    private val pixelIcons = ConcurrentHashMap<String, String>()

    @Composable
    public fun icon(name: String): String {
        val themed = componentsBridge().themeIcon(name)
        if (themed != name || current.style != ThemeStyle.Pixel) return themed
        return pixelIcons[name] ?: name
    }

    @JvmStatic
    public fun registerPixelIcon(icon: String, pixelIcon: String) {
        pixelIcons[icon] = pixelIcon
    }

    @JvmStatic
    public fun registerPixelIcons(icons: Map<String, String>) {
        pixelIcons.putAll(icons)
    }

    internal fun registeredPixelIcon(name: String): String? = pixelIcons[name]

    @JvmStatic
    public fun custom(base: GoonConfigUITheme, id: String, name: String, block: ThemeBuilder.() -> Unit): GoonConfigUITheme {
        require(id.isNotBlank()) { "A custom theme needs a non-blank id" }
        return componentsBridge().customTheme(base, id, name, ThemeBuilder().apply(block))
    }

    @JvmStatic
    public var logoOverride: String? by mutableStateOf(null)
        private set

    @JvmStatic
    public fun overrideLogo(path: String?) {
        logoOverride = path?.takeIf { it.isNotBlank() }
    }

    @JvmStatic
    public var brandIconOverride: String? by mutableStateOf(null)
        private set

    @JvmStatic
    public fun overrideBrandIcon(path: String?) {
        brandIconOverride = path?.takeIf { it.isNotBlank() }
    }
}

@ExperimentalGoonConfigUiApi
@Composable
public fun ProvideGoonConfigTheme(
    @IntroducedAt("1.8.0") theme: GoonConfigUITheme? = null,
    @IntroducedAt("1.8.0") scaleToUi: Boolean = false,
    content: @Composable () -> Unit,
) {
    val nested = LocalThemeProvided.current
    if (nested && theme == null && !scaleToUi) {
        content()
        return
    }
    componentsBridge().ProvideTheme(theme, scaleToUi) {
        if (nested) {
            content()
        } else {
            CompositionLocalProvider(LocalThemeProvided provides true) {
                ProvideGoonConfigTextContextMenu { ContextMenuRoot { FeedbackHosts(content) } }
            }
        }
    }
}

private val LocalThemeProvided = staticCompositionLocalOf { false }
