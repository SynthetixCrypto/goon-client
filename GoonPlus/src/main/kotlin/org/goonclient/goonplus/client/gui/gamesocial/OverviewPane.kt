@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui.gamesocial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.ControlSize
import org.goonclient.goonconfig.api.ui.v1.components.Text
import org.goonclient.goonplus.client.gui.SOCIAL_ASSETS
import org.goonclient.goonconfig.api.ui.v1.components.ControlStyle
import org.goonclient.goonconfig.api.ui.v1.components.IconButton
import org.goonclient.goonconfig.api.ui.v1.components.TextButton
import org.goonclient.goonconfig.api.ui.v1.components.TooltipPlacement
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme
import org.goonclient.goonplus.client.gui.SocialTextPrimary
import org.goonclient.goonplus.client.gui.ThemedIcon
import org.goonclient.goonconfig.api.ui.v1.components.contextMenu
import org.goonclient.goonplus.client.gui.lobbysocial.friendRowItems
import org.goonclient.goonplus.client.gui.lobbyshell.PartyActions
import org.goonclient.goonplus.client.gui.lobbyshell.PartySeats
import org.goonclient.goonplus.client.gui.lobbyshell.card
import org.goonclient.goonplus.client.gui.lobbysocial.InboxItem
import org.goonclient.goonplus.client.gui.lobbysocial.PersonHead
import org.goonclient.goonplus.client.gui.lobbysocial.ScrollFade
import org.goonclient.goonplus.client.gui.lobbysocial.SocialDialog
import org.goonclient.goonplus.client.gui.lobbysocial.SocialHost
import org.goonclient.goonplus.client.gui.lobbysocial.SocialHosting
import org.goonclient.goonplus.client.gui.lobbysocial.SocialPageState
import org.goonclient.goonplus.client.gui.lobbysocial.SocialPerson
import org.goonclient.goonplus.client.gui.lobbysocial.SocialSnapshot
import org.goonclient.goonplus.client.network.http.responses.Party
import org.goonclient.goonplus.client.party.PartyRepository
import org.goonclient.goonconfig.api.ui.v1.components.EmptyState
import org.goonclient.goonconfig.api.ui.v1.components.SectionHeader
import org.goonclient.goonconfig.api.ui.v1.components.selectableRow
import org.goonclient.goonconfig.api.ui.v1.components.SelectionDefaults
import org.goonclient.goonconfig.api.ui.v1.a11y.A11yRole

private const val SEAT_COLUMNS = 4
private const val FRIEND_COLUMNS = 2
private const val MAX_FRIENDS = 8

private val SectionGap = 12.dp

@Composable
internal fun OverviewPane(host: SocialHost, state: SocialPageState, snapshot: SocialSnapshot, invites: List<InboxItem>, onVoice: () -> Unit, modifier: Modifier) {
    val current by PartyRepository.party.collectAsState()
    val party = current
    val online = snapshot.friends.filter { friend -> friend.online && party?.member(friend.id) == null }
    if (invites.isEmpty() && party == null && online.isEmpty() && snapshot.hosting == null) {
        QuietOverview(state, snapshot, modifier)
        return
    }
    ScrollFade(modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp), 28.dp) {
        if (invites.isNotEmpty()) InvitesSection(invites)
        if (party != null) PartySection(host, party, onVoice)
        if (online.isNotEmpty()) FriendsSection(state, online)
        snapshot.hosting?.let { HostingSection(it) }
        Spacer(Modifier.height(SectionGap))
    }
}

@Composable
private fun QuietOverview(state: SocialPageState, snapshot: SocialSnapshot, modifier: Modifier) {
    EmptyState(if (snapshot.friends.isEmpty()) "Add a friend to see them here" else "None of your friends are online", modifier) {
        AddFriendButton(state)
    }
}

@Composable
private fun AddFriendButton(state: SocialPageState) {
    TextButton(
        text = "Add friend",
        icon = SOCIAL_ASSETS + "user-plus-01.svg",
        onClick = { state.dialog = SocialDialog.AddFriend },
        modifier = Modifier,
        style = ControlStyle.Primary,
        enabled = true,
        size = ControlSize.Large,
    )
}

@Composable
private fun InvitesSection(invites: List<InboxItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(SectionGap)) {
        SectionHeader("Invites ${invites.size}")
        Column(Modifier.fillMaxWidth().card()) {
            invites.forEachIndexed { index, item -> InviteRow(item, index > 0, roomy = true) }
        }
    }
}

@Composable
private fun PartySection(host: SocialHost, party: Party, onVoice: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(SectionGap)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionHeader("Party ${party.members.size} of ${PartyRepository.MAX_MEMBERS}", Modifier.weight(1f))
            PartyActions(party, onVoice)
        }
        PartySeats(host, party, SEAT_COLUMNS)
    }
}

@Composable
private fun FriendsSection(state: SocialPageState, online: List<SocialPerson>) {
    Column(verticalArrangement = Arrangement.spacedBy(SectionGap)) {
        SectionHeader("Online ${online.size}")
        online.take(MAX_FRIENDS).chunked(FRIEND_COLUMNS).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(SectionGap)) {
                pair.forEach { FriendCell(state, it, Modifier.weight(1f)) }
                if (pair.size < FRIEND_COLUMNS) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun FriendCell(state: SocialPageState, person: SocialPerson, modifier: Modifier) {
    Row(
        modifier
            .height(52.dp)
            .contextMenu { friendRowItems(state, person) }
            .selectableRow(false, { state.toggle(person) }, "${person.name}, ${person.status}", role = A11yRole.Button)
            .padding(start = 8.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PersonHead(person, 38.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(person.name, color = SelectionDefaults.itemContentColor(false), style = GoonConfigTheme.current.typography.body.copy(fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false)
            Text(person.status, color = SelectionDefaults.itemSecondaryColor(false, rest = GoonConfigTheme.current.mutedText), style = GoonConfigTheme.current.typography.small, maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false)
        }
        IconButton(icon = SOCIAL_ASSETS + "message-chat-circle.svg", contentDescription = "Message", onClick = { state.source.message(person) }, modifier = Modifier.size(34.dp), tint = GoonConfigTheme.current.textColor, tooltipPlacement = TooltipPlacement.BelowStart)
    }
}

@Composable
private fun HostingSection(name: String) {
    Column(verticalArrangement = Arrangement.spacedBy(SectionGap)) {
        SectionHeader("Hosting")
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ThemedIcon(SOCIAL_ASSETS + "globe-01.svg", SocialTextPrimary, 18.dp)
            Text(name, modifier = Modifier.weight(1f), style = GoonConfigTheme.current.typography.body.copy(fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false)
            TextButton(text = "Stop hosting", onClick = SocialHosting::stop, modifier = Modifier, size = ControlSize.Large)
        }
    }
}
