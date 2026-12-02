package org.goonclient.goonplus.client.cosmetics.outfits

import org.goonclient.goonplus.libs.ktor.client.plugins.ClientRequestException
import org.goonclient.goonplus.libs.ktor.client.plugins.ServerResponseException
import org.goonclient.goonplus.libs.ktor.client.request.setBody
import org.goonclient.goonplus.libs.ktor.http.ContentType
import org.goonclient.goonplus.libs.ktor.http.HttpMethod
import org.goonclient.goonplus.libs.ktor.http.HttpStatusCode
import org.goonclient.goonplus.libs.ktor.http.contentType
import kotlinx.serialization.json.JsonObject
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.cosmetics.MojangSkinException
import org.goonclient.goonplus.client.network.http.requestBodyAuthorized
import org.goonclient.goonplus.client.privacy.OnlineServicesDisabledException
import org.goonclient.goonplus.privacy.PrivacyConsent

internal object OutfitApi {
    const val PRIVACY_MESSAGE =
        "Outfits need the Terms of Service and Privacy Policy. Accept them under Privacy in the GoonPlus settings."
    private const val OFFLINE_MESSAGE = "Couldn't reach the GoonPlus servers."

    fun url(path: String): String = "${GoonPlusConfig.apiUrl}$path"

    fun allowed(): Boolean = PrivacyConsent.allowsOnlineServices()

    fun <T> privacyFailure(): Result<T> = Result.failure(OutfitException(PRIVACY_MESSAGE))

    suspend inline fun <reified T> send(
        method: HttpMethod,
        path: String,
        body: JsonObject? = null,
    ): Result<T> = GoonPlusClient.HTTP.requestBodyAuthorized<T>(url(path), method) {
        if (body != null) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    fun failureMessage(error: Throwable, notFound: String, conflict: String, badRequest: String): String = when (error) {
        is OutfitException -> error.message ?: OFFLINE_MESSAGE
        is MojangSkinException -> error.message ?: OFFLINE_MESSAGE
        is OnlineServicesDisabledException -> PRIVACY_MESSAGE
        is ClientRequestException -> when (error.response.status) {
            HttpStatusCode.NotFound -> notFound
            HttpStatusCode.Conflict -> conflict
            HttpStatusCode.BadRequest -> backendText(error) ?: badRequest
            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden ->
                "Couldn't sign in to GoonPlus. Try again in a moment."
            HttpStatusCode.TooManyRequests -> "Too many changes at once. Try again in a moment."
            else -> backendText(error) ?: OFFLINE_MESSAGE
        }
        is ServerResponseException -> "The GoonPlus servers are having trouble. Try again later."
        else -> OFFLINE_MESSAGE
    }

    private fun backendText(error: ClientRequestException): String? =
        error.message.substringAfter("Text: \"", "").substringBeforeLast('"').trim().takeIf { it.isNotBlank() }
}
