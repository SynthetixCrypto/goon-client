@file:JvmName("HudColors")
@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonconfig.api.hud.v1

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.goonclient.compose.render.GoonColor
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
public fun GoonColor.toComposeColor(): Color = Color(argb)

@ExperimentalGoonConfigUiApi
public fun Color.toGoonColor(): GoonColor = GoonColor(toArgb())

@ExperimentalGoonConfigUiApi
public fun Int.argbToColor(): Color = Color(this)
