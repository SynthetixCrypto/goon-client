package org.goonclient.goonplus.client.network.http

import org.goonclient.goonplus.libs.ktor.client.request.post
import org.goonclient.goonplus.libs.ktor.client.request.setBody
import org.goonclient.goonplus.libs.ktor.http.ContentType
import org.goonclient.goonplus.libs.ktor.http.contentType
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.http.responses.OidcAuthorizeRequest
import org.goonclient.goonplus.client.network.http.responses.OidcAuthorizeResponse
import org.goonclient.goonplus.client.network.http.responses.OidcTokenRequest
import org.goonclient.goonplus.client.network.http.responses.OidcTokenResponse
import org.goonclient.goonplus.client.utils.runSuspendCatching

object OidcApi {
    suspend fun authorize(clientId: String, redirectUri: String, codeChallenge: String): Result<OidcAuthorizeResponse> =
        GoonPlusClient.HTTP.postBodyAuthorized("${GoonPlusConfig.apiUrl}/oidc/authorize") {
            contentType(ContentType.Application.Json)
            setBody(OidcAuthorizeRequest(clientId, redirectUri, codeChallenge, "S256"))
        }

    suspend fun token(clientId: String, redirectUri: String, code: String, codeVerifier: String): Result<OidcTokenResponse> = runSuspendCatching {
        GoonPlusClient.HTTP.post("${GoonPlusConfig.apiUrl}/oidc/token") {
            contentType(ContentType.Application.Json)
            setBody(OidcTokenRequest(code = code, clientId = clientId, redirectUri = redirectUri, codeVerifier = codeVerifier))
        }.bodyOrThrow()
    }
}
