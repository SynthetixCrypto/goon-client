@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonconfig.api.ui.v1.components

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.a11y.Motion
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme

private const val BARE_DISABLED_ALPHA = 0.35f

@Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
@ExperimentalGoonConfigUiApi
@Composable
public fun IconButton(iconName: String, modifier: Modifier, onClick: () -> Unit) {
    BareIconButton(iconName, modifier, GoonConfigTheme.current.textColor.copy(alpha = 0.7f), GoonConfigTheme.current.textColor, true, false, onClick)
}

@Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
@ExperimentalGoonConfigUiApi
@Composable
public fun IconButton(iconName: String, modifier: Modifier, enabled: Boolean, onClick: () -> Unit) {
    val textColor = GoonConfigTheme.current.textColor
    BareIconButton(iconName, modifier, textColor.copy(alpha = 0.7f), textColor, enabled, false, onClick)
}

@Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
@ExperimentalGoonConfigUiApi
@Composable
public fun IconButton(
    iconName: String,
    modifier: Modifier,
    foreground: Color,
    hoveredForeground: Color,
    enabled: Boolean,
    hoverBorder: Boolean,
    onClick: () -> Unit,
) {
    BareIconButton(iconName, modifier, foreground, hoveredForeground, enabled, hoverBorder, onClick)
}

@Composable
private fun BareIconButton(
    iconName: String,
    modifier: Modifier,
    foreground: Color,
    hoveredForeground: Color,
    enabled: Boolean,
    hoverBorder: Boolean,
    onClick: () -> Unit,
) {
    val theme = GoonConfigTheme.current
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val tint by Motion.animateColorAsState(
        when {
            !enabled -> theme.textColorSecondary.copy(alpha = BARE_DISABLED_ALPHA)
            hovered -> hoveredForeground
            else -> foreground
        },
        label = "bareIconTint",
    )
    val outline by Motion.animateColorAsState(
        if (hoverBorder && enabled && hovered) theme.borderColor else theme.borderColor.copy(alpha = 0f),
        label = "bareIconBorder",
    )
    val shape = theme.buttonShape
    Icon(
        iconName,
        null,
        Modifier
            .goonConfigClickable(null, onClick, enabled = enabled, shape = shape, indication = false, interactionSource = source)
            .then(modifier)
            .then(if (hoverBorder) Modifier.border(1.dp, outline, shape).padding(4.dp) else Modifier),
        tint,
    )
}
