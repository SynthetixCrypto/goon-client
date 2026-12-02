package org.goonclient.goonplus.client.network.http.responses

import kotlinx.serialization.Serializable

@Serializable
data class SetEquippedCosmeticsRequest(
    val equipped: Map<BodySlot, Int?>,
)
