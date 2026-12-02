package org.goonclient.goonplus.client.network.http

import org.goonclient.goonplus.libs.ktor.client.plugins.ClientRequestException
import org.goonclient.goonplus.libs.ktor.client.plugins.ServerResponseException
import org.goonclient.goonplus.libs.ktor.client.request.setBody
import org.goonclient.goonplus.libs.ktor.client.statement.bodyAsText
import org.goonclient.goonplus.libs.ktor.http.ContentType
import org.goonclient.goonplus.libs.ktor.http.HttpMethod
import org.goonclient.goonplus.libs.ktor.http.HttpStatusCode
import org.goonclient.goonplus.libs.ktor.http.contentType
import org.goonclient.goonplus.libs.ktor.http.isSuccess
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.goonclient.goonplus.client.network.http.responses.LinkedAccountInfo
import org.goonclient.goonplus.client.network.http.responses.PlayerStatus
import org.goonclient.goonplus.client.network.http.responses.PlayerStatusBody
import org.goonclient.goonplus.client.network.http.responses.StartLinkResponse
import org.goonclient.goonplus.client.utils.runSuspendCatching

@Serializable
private data class LinkPuidRequest(@SerialName("product_user_id") val productUserId: String)

object AccountApi {
    suspend fun linkPuid(productUserId: String): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.postAuthorized("${GoonPlusConfig.apiUrl}/account/link-puid") {
            contentType(ContentType.Application.Json)
            setBody(LinkPuidRequest(productUserId))
        }
        Unit
    }

    suspend fun status(): Result<PlayerStatus> =
        GoonPlusClient.HTTP.getBodyAuthorized<PlayerStatusBody>("${GoonPlusConfig.apiUrl}/account/status").map { it.status }

    suspend fun setStatus(status: PlayerStatus): Result<Unit> = runSuspendCatching {
        val response = GoonPlusClient.HTTP.requestAuthorized("${GoonPlusConfig.apiUrl}/account/status", HttpMethod.Put) {
            contentType(ContentType.Application.Json)
            setBody(PlayerStatusBody(status))
        }
        check(response.status.isSuccess()) { "HTTP ${response.status.value}: ${response.bodyAsText()}" }
    }

    suspend fun links(): Result<List<LinkedAccountInfo>> =
        GoonPlusClient.HTTP.getBodyAuthorized<List<LinkedAccountInfo>>("${GoonPlusConfig.apiUrl}/account/links")

    suspend fun startDiscordLink(): Result<String> =
        GoonPlusClient.HTTP.postBodyAuthorized<StartLinkResponse>("${GoonPlusConfig.apiUrl}/account/links/discord").map { it.url }

    suspend fun unlink(provider: String): Result<Unit> = runSuspendCatching {
        val response = GoonPlusClient.HTTP.deleteAuthorized("${GoonPlusConfig.apiUrl}/account/links/$provider")
        if (!response.status.isSuccess() && response.status != HttpStatusCode.NotFound) {
            val text = response.bodyAsText()
            throw if (response.status.value >= 500) ServerResponseException(response, text) else ClientRequestException(response, text)
        }
    }
}
