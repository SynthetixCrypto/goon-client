package org.goonclient.goonconfig.api.ui.v1.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.internal.componentsBridge

@Deprecated("Returns a placeholder width outside an option row. Use currentOptionWidthOrNull.", ReplaceWith("currentOptionWidthOrNull"))
@ExperimentalGoonConfigUiApi
public val currentOptionWidth: Dp
    @Composable get() = componentsBridge().optionWidth()

@ExperimentalGoonConfigUiApi
public val currentOptionWidthOrNull: Dp?
    @Composable get() = componentsBridge().optionWidthOrNull()
