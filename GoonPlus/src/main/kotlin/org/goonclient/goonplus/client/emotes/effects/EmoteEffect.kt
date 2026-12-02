package org.goonclient.goonplus.client.emotes.effects

import net.minecraft.resources.Identifier
import org.goonclient.goonplus.client.bedrock.model.BedrockEffectModel

data class EmoteEffect(
    val texture: Identifier,
    val model: BedrockEffectModel,
)
