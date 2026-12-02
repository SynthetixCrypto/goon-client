package org.goonclient.goonplus.client.emotes.registry

import net.minecraft.resources.Identifier
import org.goonclient.goonplus.GoonPlusConstants

internal data class EmotePack(val name: String) {
    fun emoteIdFor(animationName: String): Identifier {
        val path = when {
            animationName == name || animationName.startsWith("$name.") -> name
            else -> animationName
        }

        return emoteAsset("emotes/$path")
    }
}

internal fun String.animationStem(): String =
    removeSuffix(".json").removeSuffix(".animation")

private fun emoteAsset(path: String): Identifier =
    Identifier.fromNamespaceAndPath(GoonPlusConstants.ID, path)
