package org.goonclient.goonplus.client.emotes.playback

import org.goonclient.goonplus.client.bedrock.playback.BoneTransform
import org.goonclient.goonplus.client.emotes.Emote

data class EmotePlaybackSnapshot(
    val emote: Emote,
    val sample: Map<String, BoneTransform>,
    val playerWeight: Float,
    val effectPoseWeight: Float = playerWeight,
)
