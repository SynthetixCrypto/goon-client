@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui.lobbyshell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.ProvideThemeVariant
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme

private val LocalUserLight = compositionLocalOf<Boolean?> { null }

@Composable
internal fun LobbyDarkChrome(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalUserLight provides GoonConfigTheme.current.isLight) {
        ProvideThemeVariant(dark = true, keepAccent = true, content = content)
    }
}

@Composable
internal fun LobbyUserTheme(content: @Composable () -> Unit) {
    val light = LocalUserLight.current
    if (light == null) content() else ProvideThemeVariant(dark = !light, keepAccent = true, content = content)
}
