package org.goonclient.goonplus.client.network.http

import org.goonclient.goonplus.libs.ktor.client.plugins.ClientRequestException
import org.goonclient.goonplus.libs.ktor.client.request.setBody
import org.goonclient.goonplus.libs.ktor.http.ContentType
import org.goonclient.goonplus.libs.ktor.http.HttpStatusCode
import org.goonclient.goonplus.libs.ktor.http.contentType
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.http.responses.PlayerLookupResponse
import org.goonclient.goonplus.client.network.http.responses.ResolvePlayersRequest
import org.goonclient.goonplus.client.network.http.responses.ResolvePlayersResponse

object PlayersApi {
    suspend fun resolve(ids: List<String>): Result<Map<String, String>> =
        GoonPlusClient.HTTP.postBodyAuthorized<ResolvePlayersResponse>("${GoonPlusConfig.apiUrl}/players/resolve") {
            contentType(ContentType.Application.Json)
            setBody(ResolvePlayersRequest(ids))
        }.map { response -> response.players.associate { it.id to it.username } }

    suspend fun lookupByUsername(username: String): Result<String?> =
        GoonPlusClient.HTTP.getBodyAuthorized<PlayerLookupResponse>("${GoonPlusConfig.apiUrl}/players/by-username/$username")
            .map<String?, PlayerLookupResponse> { it.id }
            .recoverCatching { error ->
                if (error is ClientRequestException && error.response.status == HttpStatusCode.NotFound) {
                    null
                } else {
                    throw error
                }
            }
}
