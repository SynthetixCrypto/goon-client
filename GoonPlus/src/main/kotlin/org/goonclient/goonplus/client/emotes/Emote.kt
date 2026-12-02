package org.goonclient.goonplus.client.emotes

import net.minecraft.resources.Identifier
import org.goonclient.goonplus.client.bedrock.animation.BedrockAnimation
import org.goonclient.goonplus.client.emotes.conditions.EmoteRules
import org.goonclient.goonplus.client.emotes.effects.EmoteEffect

data class Emote(
    val id: Identifier,
    val animation: BedrockAnimation,
    val effects: List<EmoteEffect> = emptyList(),
    val rules: EmoteRules = EmoteRules.DEFAULT,
)
