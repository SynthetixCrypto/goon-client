package org.goonclient.goonplus.client.network.http

import org.goonclient.goonplus.libs.ktor.client.request.parameter
import org.goonclient.goonplus.libs.ktor.client.request.setBody
import org.goonclient.goonplus.libs.ktor.http.ContentType
import org.goonclient.goonplus.libs.ktor.http.contentType
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.http.responses.CreateGroupRequest
import org.goonclient.goonplus.client.network.http.responses.EditGroupMessageRequest
import org.goonclient.goonplus.client.network.http.responses.GroupMessage
import org.goonclient.goonplus.client.network.http.responses.GroupSummary
import org.goonclient.goonplus.client.network.http.responses.SendGroupMessageRequest
import org.goonclient.goonplus.client.social.ChatIdentity.applyActAs
import org.goonclient.goonplus.client.utils.runSuspendCatching

object GroupsApi {
    suspend fun listPage(cursor: String?): Result<CursorPage<GroupSummary>> =
        GoonPlusClient.HTTP.pageAuthorized("${GoonPlusConfig.apiUrl}/v1/groups", cursor) { applyActAs() }

    suspend fun delegations(): Result<List<String>> =
        GoonPlusClient.HTTP.getBodyAuthorized("${GoonPlusConfig.apiUrl}/groups/delegations")

    suspend fun openDirectMessage(player: String): Result<GroupSummary> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/groups/dm/$player")

    suspend fun createGroup(name: String, members: List<String>): Result<GroupSummary> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/groups") {
            contentType(ContentType.Application.Json)
            setBody(CreateGroupRequest(name, members))
        }

    suspend fun addMember(groupId: Int, player: String): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.postAuthorized("${GoonPlusConfig.apiUrl}/groups/$groupId/members/$player")
        Unit
    }

    suspend fun removeMember(groupId: Int, player: String): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.deleteAuthorized("${GoonPlusConfig.apiUrl}/groups/$groupId/members/$player")
        Unit
    }

    suspend fun messages(groupId: Int, before: Long? = null, limit: Long? = null): Result<List<GroupMessage>> =
        GoonPlusClient.HTTP.getBodyAuthorized("${GoonPlusConfig.apiUrl}/groups/$groupId/messages") {
            applyActAs()
            if (before != null) parameter("before", before)
            if (limit != null) parameter("limit", limit)
        }

    suspend fun sendMessage(groupId: Int, content: String, idempotencyKey: String? = null): Result<GroupMessage> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/groups/$groupId/messages") {
            applyActAs()
            contentType(ContentType.Application.Json)
            setBody(SendGroupMessageRequest(content, idempotencyKey))
        }

    suspend fun editMessage(groupId: Int, messageId: Long, content: String): Result<GroupMessage> =
        GoonPlusClient.HTTP.patchBodyAuthorized("${GoonPlusConfig.apiUrl}/groups/$groupId/messages/$messageId") {
            applyActAs()
            contentType(ContentType.Application.Json)
            setBody(EditGroupMessageRequest(content))
        }

    suspend fun deleteMessage(groupId: Int, messageId: Long): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.deleteAuthorized("${GoonPlusConfig.apiUrl}/groups/$groupId/messages/$messageId") { applyActAs() }
        Unit
    }

    suspend fun markRead(groupId: Int, messageId: Long): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.postAuthorized("${GoonPlusConfig.apiUrl}/groups/$groupId/read/$messageId") { applyActAs() }
        Unit
    }

    suspend fun claim(groupId: Int): Result<GroupSummary> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/groups/$groupId/claim") { applyActAs() }
}
