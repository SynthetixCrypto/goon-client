package org.goonclient.goonplus.client.gui.screens.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyLayout
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyPage
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyShell
import org.goonclient.goonplus.client.gui.lobbyshell.PageScrim
import org.goonclient.goonplus.client.gui.screens.ScreenShell
import org.goonclient.goonplus.client.gui.screens.ShellPanel
import org.goonclient.goonplus.client.utils.ClientPlatform

@Composable
internal fun SettingsLobbyPage(lobby: LobbyShell) {
    Box(Modifier.fillMaxSize()) {
        PageScrim()
        ShellPanel(
            "Settings",
            { lobby.show(LobbyPage.Home) },
            ScreenShell.Lobby,
            Modifier
                .padding(start = LobbyLayout.Margin, end = LobbyLayout.Margin, top = LobbyLayout.Top, bottom = LobbyLayout.PageBottom)
                .fillMaxSize(),
        ) {
            SettingsBody({ ClientPlatform.currentScreen() })
        }
    }
}
