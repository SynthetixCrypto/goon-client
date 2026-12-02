package org.goonclient.goonplus.client.network.http

import org.goonclient.goonplus.libs.ktor.client.request.parameter
import org.goonclient.goonplus.libs.ktor.client.request.setBody
import org.goonclient.goonplus.libs.ktor.http.ContentType
import org.goonclient.goonplus.libs.ktor.http.contentType
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.http.responses.GlobalChatMessage
import org.goonclient.goonplus.client.network.http.responses.SendGlobalChatMessageRequest

object GlobalChatApi {
    suspend fun history(before: Long? = null, limit: Long? = null): Result<List<GlobalChatMessage>> =
        GoonPlusClient.HTTP.getBodyAuthorized("${GoonPlusConfig.apiUrl}/chat/global") {
            if (before != null) parameter("before", before)
            if (limit != null) parameter("limit", limit)
        }

    suspend fun send(content: String): Result<GlobalChatMessage> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/chat/global") {
            contentType(ContentType.Application.Json)
            setBody(SendGlobalChatMessageRequest(content))
        }
}
