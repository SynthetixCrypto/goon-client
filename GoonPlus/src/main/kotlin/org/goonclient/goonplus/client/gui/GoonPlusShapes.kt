@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.Icon
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigUITheme
import org.goonclient.goonconfig.api.ui.v1.theme.ThemeStyle
import org.goonclient.goonconfig.internal.ui.themes.CatppuccinFrappe
import org.goonclient.goonconfig.internal.ui.themes.CatppuccinLatte
import org.goonclient.goonconfig.internal.ui.themes.CatppuccinMacchiato
import org.goonclient.goonconfig.internal.ui.themes.CatppuccinMocha
import org.goonclient.goonconfig.internal.ui.themes.NordDark
import org.goonclient.goonconfig.internal.ui.themes.NordLight
import org.goonclient.goonconfig.internal.ui.themes.UITheme
import org.goonclient.goonconfig.internal.ui.themes.palette

private const val LIGHT_SUFFIX = " Light"
private const val DARK_SUFFIX = " Dark"

internal val GoonConfigUITheme.isLightTheme: Boolean
    get() = isLight

internal val GoonConfigUITheme.isMinecraftStyle: Boolean
    get() = style == ThemeStyle.Pixel

internal val GoonConfigUITheme.isGlassStyle: Boolean
    get() = style == ThemeStyle.Glass

private val GoonConfigUITheme.family: String
    get() = (this as? UITheme)?.palette?.group ?: name.removeSuffix(LIGHT_SUFFIX).removeSuffix(DARK_SUFFIX)

private val familyThemes: List<GoonConfigUITheme> by lazy {
    GoonConfigTheme.builtIn() + listOf(CatppuccinLatte, CatppuccinMocha, CatppuccinMacchiato, CatppuccinFrappe, NordDark, NordLight)
}

internal fun GoonConfigUITheme.familyVariant(light: Boolean): GoonConfigUITheme? {
    if (isLightTheme == light) return this
    val family = family
    return familyThemes.firstOrNull { it.family == family && it.isLightTheme == light }
}

internal val isMinecraftTheme: Boolean
    @Composable
    get() = GoonConfigTheme.current.isMinecraftStyle

// pixel versions of GoonPlus icons, by file name: GoonConfig's where it has one, else GoonPlus's own
private val GoonPlusPixelIcons = mapOf(
    "user-01" to "user-01",
    "log-in-04" to "log-in-04",
    "log-out-04" to "log-out-04",
    "diamond-01" to "diamond-01",
    "minecraft-block" to "minecraft-block",
    "video-recorder" to "video-recorder",
    // Mod Menu's button
    "package-01" to "minecraft-block",
)
private val MinecraftIcons = mapOf(
    "settings-02" to "cog",
    "users-01" to "profiles",
    "globe-01" to "cloud",
    "message-chat-circle" to "text",
    "bell-01" to "bell",
    "x-close" to "close",
    "moon-star" to "moon",
    "sun" to "sun",
    "refresh-cw-01" to "refresh",
    "trash-01" to "trash",
    "copy-01" to "copy",
    "link-external-01" to "external-link",
    "chevron-up" to "up",
    "chevron-right" to "right-arrow",
    "chevron-left" to "left-arrow",
    "check" to "tick",
    "check-circle" to "check-circle",
    "search-lg" to "search",
    "search" to "search",
    "plus" to "plus",
    "dots-vertical" to "dots-vertical",
    "alert-triangle" to "alert-circle",
    "check-verified" to "check-circle",
    "left-arrow" to "left-arrow",
    "right-arrow" to "right-arrow",
    "loading-02" to "refresh",
    "stars" to "star",
    "zap" to "lightning-01",
)
private val PixelIconDirectories = listOf(
    "assets/goonplus/mainmenu/",
    "assets/goonplus/ico/",
    "assets/goonplus/onboarding/",
)

internal fun registerGoonPlusPixelIcons() {
    val icons = LinkedHashMap<String, String>()
    for (directory in PixelIconDirectories) {
        for ((name, pixel) in MinecraftIcons) icons["$directory$name.svg"] = pixel
        for ((name, pixel) in GoonPlusPixelIcons) icons["$directory$name.svg"] = "assets/goonplus/mainmenu/minecraft/$pixel.svg"
    }
    GoonConfigTheme.registerPixelIcons(icons)
}

@Composable
internal fun ThemedIcon(path: String, color: Color, size: Dp, modifier: Modifier = Modifier) {
    Icon(name = path, contentDescription = null, tint = color, modifier = modifier.size(size))
}

@Composable
internal fun ppShapeOf(
    topStart: Dp = 0.dp,
    topEnd: Dp = 0.dp,
    bottomEnd: Dp = 0.dp,
    bottomStart: Dp = 0.dp,
): Shape {
    val start = GoonConfigTheme.shape(topStart) as? CornerBasedShape
    val end = GoonConfigTheme.shape(topEnd) as? CornerBasedShape
    val endBottom = GoonConfigTheme.shape(bottomEnd) as? CornerBasedShape
    val startBottom = GoonConfigTheme.shape(bottomStart) as? CornerBasedShape
    if (start == null || end == null || endBottom == null || startBottom == null) return RectangleShape
    return RoundedCornerShape(start.topStart, end.topEnd, endBottom.bottomEnd, startBottom.bottomStart)
}
