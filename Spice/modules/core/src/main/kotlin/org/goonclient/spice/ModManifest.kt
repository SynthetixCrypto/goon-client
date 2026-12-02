package org.goonclient.spice

import kotlinx.serialization.Serializable

@Serializable
data class ModManifest(
    val version: String? = null
)
