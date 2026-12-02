package org.goonclient.goonplus.client.social

import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.event.v1.eventHandler
import org.goonclient.goonconfig.api.notifications.v1.Notifications
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.network.http.SessionsApi
import org.goonclient.goonplus.client.network.http.responses.SessionInvite
import org.goonclient.goonplus.client.network.http.responses.SessionResponse
import org.goonclient.goonplus.client.network.p2p.P2PSessionManager
import org.goonclient.goonplus.client.network.websocket.ClientboundPacket
import org.goonclient.goonplus.events.WebSocketMessage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object SessionsRepository {
    private val LOGGER = LogManager.getLogger()

    private val _incomingInvites = MutableStateFlow<List<SessionInvite>>(emptyList())
    val incomingInvites = _incomingInvites.asStateFlow()

    private val _acceptedInvites = MutableSharedFlow<SessionInvite>(extraBufferCapacity = 8)

    val acceptedInvites = _acceptedInvites.asSharedFlow()

    fun earlyInitialize() {
        eventHandler<WebSocketMessage> { event ->
            when (val packet = event.packet) {
                is ClientboundPacket.SessionInviteReceived -> {
                    refreshIncoming()
                    notifyInviteReceived(packet.inviteId, packet.sender)
                }
                is ClientboundPacket.SessionInviteUpdated -> {
                    refreshIncoming()
                }
                else -> {}
            }
            Unit
        }
    }

    fun refreshIncoming() = GoonPlusClient.SCOPE.launch {
        SessionsApi.incomingInvites()
            .onSuccess { _incomingInvites.value = it }
            .onFailure { LOGGER.error("Failed to refresh incoming session invites", it) }
    }

    fun host(eosSessionId: String? = null, onResult: (Result<SessionResponse>) -> Unit = {}) = GoonPlusClient.SCOPE.launch {
        val result = SessionsApi.create(eosSessionId)
        result.onFailure {
            LOGGER.error("Failed to host a session", it)
            SocialErrors.emit("Couldn't start hosting", it)
        }
        onResult(result)
    }

    fun close(sessionId: String) = GoonPlusClient.SCOPE.launch {
        SessionsApi.close(sessionId).onFailure { LOGGER.error("Failed to close session $sessionId", it) }
    }

    fun invite(sessionId: String, player: String, onFailure: () -> Unit = {}) = GoonPlusClient.SCOPE.launch {
        SessionsApi.invite(sessionId, player).onFailure {
            LOGGER.error("Failed to invite $player to session $sessionId", it)
            SocialErrors.emit("Couldn't send session invite", it)
            onFailure()
        }
    }

    fun accept(invite: SessionInvite) = GoonPlusClient.SCOPE.launch {
        SessionsApi.acceptInvite(invite.id)
            .onSuccess {
                refreshIncoming()
                _acceptedInvites.emit(invite)
            }
            .onFailure {
                LOGGER.error("Failed to accept session invite ${invite.id}", it)
                SocialErrors.emit("Couldn't accept session invite", it)
            }
    }

    fun rejoin(sessionId: String) = GoonPlusClient.SCOPE.launch {
        val invites = SessionsApi.incomingInvites().getOrElse {
            LOGGER.error("Failed to look up session $sessionId to rejoin it", it)
            Notifications.info("GoonPlus", "Couldn't reach Poly+ to rejoin that world")
            return@launch
        }
        _incomingInvites.value = invites
        val invite = invites.firstOrNull { it.sessionId == sessionId }
        if (invite == null) {
            P2PSessionManager.forgetRejoin()
            Notifications.info("GoonPlus", "That world has closed")
            return@launch
        }
        accept(invite)
    }

    fun decline(invite: SessionInvite) = GoonPlusClient.SCOPE.launch {
        SessionsApi.declineInvite(invite.id).onSuccess { refreshIncoming() }
            .onFailure {
                LOGGER.error("Failed to decline session invite ${invite.id}", it)
                SocialErrors.emit("Couldn't decline session invite", it)
            }
    }

    private fun notifyInviteReceived(inviteId: Int, sender: String) {
        if (SocialOverlay.isShowing()) return
        if (!NotificationDedup.shouldNotify("session_invite:$inviteId")) return
        val text = { name: String -> "$name invited you to their world" }
        val notice = Notifications.info("GoonPlus", text(PlayerNamesRepository.nameOr(sender)))
        PlayerNamesRepository.whenResolved(sender) { notice.update(message = text(it)) }
    }
}
