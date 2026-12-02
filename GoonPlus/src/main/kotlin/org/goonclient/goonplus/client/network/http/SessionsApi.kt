package org.goonclient.goonplus.client.network.http

import org.goonclient.goonplus.libs.ktor.client.request.setBody
import org.goonclient.goonplus.libs.ktor.http.ContentType
import org.goonclient.goonplus.libs.ktor.http.contentType
import org.goonclient.goonplus.GoonPlusConstants
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.http.responses.CreateSessionRequest
import org.goonclient.goonplus.client.network.http.responses.SessionInvite
import org.goonclient.goonplus.client.network.http.responses.SessionResponse
import org.goonclient.goonplus.client.network.http.responses.UpdateSessionRequest
import org.goonclient.goonplus.client.utils.runSuspendCatching

object SessionsApi {
    suspend fun create(eosSessionId: String? = null): Result<SessionResponse> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/sessions") {
            contentType(ContentType.Application.Json)
            setBody(CreateSessionRequest(eosSessionId, GoonPlusConstants.MINECRAFT_VERSION, GoonPlusConstants.LOADER))
        }

    suspend fun updateEosSessionId(sessionId: String, eosSessionId: String): Result<SessionResponse> =
        GoonPlusClient.HTTP.patchBodyAuthorized("${GoonPlusConfig.apiUrl}/sessions/$sessionId") {
            contentType(ContentType.Application.Json)
            setBody(UpdateSessionRequest(eosSessionId))
        }

    suspend fun close(sessionId: String): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.deleteAuthorized("${GoonPlusConfig.apiUrl}/sessions/$sessionId")
        Unit
    }

    suspend fun invite(sessionId: String, player: String): Result<SessionInvite> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/sessions/$sessionId/invites/$player")

    suspend fun incomingInvites(): Result<List<SessionInvite>> =
        GoonPlusClient.HTTP.getBodyAuthorized("${GoonPlusConfig.apiUrl}/sessions/invites/incoming")

    suspend fun acceptInvite(inviteId: Int): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.postAuthorized("${GoonPlusConfig.apiUrl}/sessions/invites/$inviteId/accept")
        Unit
    }

    suspend fun declineInvite(inviteId: Int): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.postAuthorized("${GoonPlusConfig.apiUrl}/sessions/invites/$inviteId/decline")
        Unit
    }
}
