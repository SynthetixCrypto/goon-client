package org.goonclient.goonplus.client.network.http

import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.http.responses.BlockedPlayer
import org.goonclient.goonplus.client.network.http.responses.Friend
import org.goonclient.goonplus.client.network.http.responses.FriendRequest
import org.goonclient.goonplus.client.utils.runSuspendCatching

object SocialApi {
    suspend fun friendsPage(cursor: String?): Result<CursorPage<Friend>> =
        GoonPlusClient.HTTP.pageAuthorized("${GoonPlusConfig.apiUrl}/v1/social/friends", cursor)

    suspend fun removeFriend(player: String): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.deleteAuthorized("${GoonPlusConfig.apiUrl}/social/friends/$player")
        Unit
    }

    suspend fun incomingRequestsPage(cursor: String?): Result<CursorPage<FriendRequest>> =
        GoonPlusClient.HTTP.pageAuthorized("${GoonPlusConfig.apiUrl}/v1/social/requests/incoming", cursor)

    suspend fun outgoingRequestsPage(cursor: String?): Result<CursorPage<FriendRequest>> =
        GoonPlusClient.HTTP.pageAuthorized("${GoonPlusConfig.apiUrl}/v1/social/requests/outgoing", cursor)

    suspend fun sendRequest(player: String): Result<FriendRequest?> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/social/requests/$player")

    suspend fun acceptRequest(id: Int): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.postAuthorized("${GoonPlusConfig.apiUrl}/social/requests/$id/accept")
        Unit
    }

    suspend fun declineRequest(id: Int): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.postAuthorized("${GoonPlusConfig.apiUrl}/social/requests/$id/decline")
        Unit
    }

    suspend fun cancelRequest(id: Int): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.deleteAuthorized("${GoonPlusConfig.apiUrl}/social/requests/$id")
        Unit
    }

    suspend fun blockedPage(cursor: String?): Result<CursorPage<BlockedPlayer>> =
        GoonPlusClient.HTTP.pageAuthorized("${GoonPlusConfig.apiUrl}/v1/social/blocked", cursor)

    suspend fun block(player: String): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.postAuthorized("${GoonPlusConfig.apiUrl}/social/blocked/$player")
        Unit
    }

    suspend fun unblock(player: String): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.deleteAuthorized("${GoonPlusConfig.apiUrl}/social/blocked/$player")
        Unit
    }
}
