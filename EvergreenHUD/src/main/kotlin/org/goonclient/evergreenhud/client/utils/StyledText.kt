@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.evergreenhud.client.utils

import net.minecraft.network.chat.Component
import org.goonclient.goonconfig.api.hud.v1.TextRun
import org.goonclient.goonconfig.api.hud.v1.toTextRuns
import org.goonclient.goonconfig.api.platform.v1.Platform
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import net.kyori.adventure.text.Component as AdventureComponent

fun Component.toTextRuns(): List<TextRun> {
    val wrapped = Platform.compatibility().wrapPlatformComponent(this) as? AdventureComponent
    if (wrapped != null) return wrapped.toTextRuns()
    val text = string
    return if (text.isEmpty()) emptyList() else listOf(TextRun(text))
}
