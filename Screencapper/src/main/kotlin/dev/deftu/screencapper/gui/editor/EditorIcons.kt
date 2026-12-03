package dev.deftu.screencapper.gui.editor

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme

internal object EditorIcons {
    private const val ROOT = "/assets/screencapper/icons"

    private val NAMES = listOf(
        "rotate-left", "rotate-right", "flip-horizontal", "flip-vertical",
        "shapes", "steps", "arrow", "rectangle", "ellipse", "line",
        "eyedropper", "pen", "marker",
    )

    fun path(name: String): String = "$ROOT/$name.svg"

    @OptIn(ExperimentalGoonConfigUiApi::class)
    fun register() {
        GoonConfigTheme.registerPixelIcons(NAMES.associate { path(it) to "$ROOT/pixel/$it.svg" })
    }
}
