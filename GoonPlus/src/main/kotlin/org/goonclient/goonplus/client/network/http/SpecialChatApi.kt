package org.goonclient.goonplus.client.network.http

import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.http.responses.SpecialChatStatus
import org.goonclient.goonplus.client.social.ChatIdentity.applyActAs

object SpecialChatApi {
    suspend fun status(): Result<SpecialChatStatus> =
        GoonPlusClient.HTTP.getBodyAuthorized("${GoonPlusConfig.apiUrl}/special-chat") { applyActAs() }
}
