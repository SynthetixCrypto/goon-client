@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui.marketplace

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.ControlSize
import org.goonclient.goonconfig.api.ui.v1.components.ControlStyle
import org.goonclient.goonconfig.api.ui.v1.components.TextButton
import org.goonclient.goonplus.client.gui.lobbyshell.ConsentStep
import org.goonclient.goonplus.client.gui.lobbyshell.ConsentWidth
import org.goonclient.goonplus.client.gui.lobbyshell.EmptyState
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyIcons
import org.goonclient.goonplus.client.gui.lobbyshell.PageScrim
import org.goonclient.goonplus.client.gui.lobbyshell.centerColumn
import org.goonclient.goonplus.client.gui.lobbyshell.panel
import org.goonclient.goonplus.client.gui.lobbyshell.rememberOnlineConsent

private const val PLAYER_SYNC_MILLIS = 1_500L

@Composable
internal fun BoxScope.MarketplacePage(onBack: () -> Unit, onWardrobe: () -> Unit) {
    val state = remember { MarketplaceState() }
    var consent by rememberOnlineConsent()
    var attempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(state, consent, attempt) {
        if (!consent) return@LaunchedEffect
        GoonPlusClient.refreshCosmeticsIfNeeded()
        state.load()
        while (true) {
            delay(PLAYER_SYNC_MILLIS)
            state.syncPlayer()
        }
    }
    PageScrim()
    when {
        !consent -> Box(centerColumn(), contentAlignment = Alignment.Center) {
            ConsentStep("The Marketplace needs online services.", Modifier.width(ConsentWidth), onBack) { consent = true }
        }
        state.phase == MarketPhase.Failed ->
            EmptyState(
                "Couldn't reach the store",
                centerColumn().panel(),
                text = "Check your connection and try again.",
                action = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(text = "Back", onClick = onBack, modifier = Modifier, style = ControlStyle.Secondary, size = ControlSize.Large)
                        TextButton(text = "Try again", icon = LobbyIcons.REFRESH, onClick = { attempt++ }, modifier = Modifier, style = ControlStyle.Primary, size = ControlSize.Large)
                    }
                },
            )
        state.phase == MarketPhase.Loading -> EmptyState("Loading the store", centerColumn().panel())
        else -> MarketplaceLayout(state, onBack, onWardrobe)
    }
}
