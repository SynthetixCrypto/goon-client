package org.goonclient.goonplus.client.cosmetics.runtime

import net.minecraft.resources.Identifier
import org.goonclient.goonplus.client.bedrock.animation.BedrockAnimation
import org.goonclient.goonplus.client.bedrock.model.BedrockEffectModel
import org.goonclient.goonplus.client.network.http.responses.BodySlot

data class AttachedCosmetic(
    val id: Identifier,
    val slot: BodySlot,
    val texture: Identifier,
    val model: BedrockEffectModel,
    val animation: BedrockAnimation? = null,
    val scale: Float = 1f,
    val textureFrameCount: Int = 1,
)
