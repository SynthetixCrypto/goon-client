package org.goonclient.goonplus.client.privacy

import org.goonclient.goonplus.libs.ktor.client.plugins.api.createClientPlugin
import org.goonclient.goonplus.libs.ktor.http.Url
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.privacy.PrivacyConsent

class OnlineServicesDisabledException(url: String) : IllegalStateException(
    "GoonPlus online features are disabled (Terms of Service / Privacy Policy not accepted): $url",
) {
    override fun fillInStackTrace(): Throwable = this
}

private const val GOONCLIENT_DOMAIN = "polyfrost.org"

fun isGoonClientHost(host: String, backendHost: String?): Boolean {
    val normalized = host.lowercase().trimEnd('.')
    if (normalized == backendHost?.lowercase()?.trimEnd('.')) return true
    return normalized == GOONCLIENT_DOMAIN || normalized.endsWith(".$GOONCLIENT_DOMAIN")
}

private fun backendHost(): String? =
    runCatching { Url(GoonPlusConfig.apiUrl.url).host }.getOrNull()

val PrivacyGate = createClientPlugin("GoonPlusPrivacyGate") {
    onRequest { request, _ ->
        if (!isGoonClientHost(request.url.host, backendHost())) return@onRequest
        if (!PrivacyConsent.allowsOnlineServices()) {
            throw OnlineServicesDisabledException(request.url.buildString())
        }
    }
}
