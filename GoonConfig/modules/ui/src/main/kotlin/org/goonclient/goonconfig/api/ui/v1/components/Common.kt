package org.goonclient.goonconfig.api.ui.v1.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.internal.componentsBridge

@ExperimentalGoonConfigUiApi
@Composable
public fun rememberInteractionSource(): MutableInteractionSource = remember { MutableInteractionSource() }

@Deprecated(
    "Use goonConfigClickable, which adds the accessibility label and role",
    ReplaceWith("goonConfigClickable(null, onClick, indication = false, interactionSource = interactionSource)"),
)
@ExperimentalGoonConfigUiApi
public fun Modifier.onClick(interactionSource: MutableInteractionSource, onClick: () -> Unit): Modifier =
    componentsBridge().onClick(this, interactionSource, true, onClick)

@Deprecated(
    "Use goonConfigClickable, which adds the accessibility label and role",
    ReplaceWith("goonConfigClickable(null, onClick, enabled = enabled, indication = false, interactionSource = interactionSource)"),
)
@ExperimentalGoonConfigUiApi
public fun Modifier.onClick(interactionSource: MutableInteractionSource, enabled: Boolean, onClick: () -> Unit): Modifier =
    componentsBridge().onClick(this, interactionSource, enabled, onClick)
