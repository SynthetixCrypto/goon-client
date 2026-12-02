package org.goonclient.goonplus.client.cosmetics.playback

import org.goonclient.goonplus.client.bedrock.playback.BedrockAnimationPlayback
import org.goonclient.goonplus.client.bedrock.playback.BoneTransform
import org.goonclient.goonplus.client.cosmetics.runtime.AttachedCosmetic
import org.goonclient.goonplus.client.render.PlayerRenderContext

object CosmeticPlayback {
    fun sample(
        cosmetic: AttachedCosmetic,
        startTimeMs: Long,
        renderContext: PlayerRenderContext,
    ): Map<String, BoneTransform> {
        val animation = cosmetic.animation ?: return emptyMap()

        return BedrockAnimationPlayback.sampleTimed(
            animation = animation,
            startTimeMs = startTimeMs,
            renderContext = renderContext,
            clampOnce = true,
        )
    }
}
