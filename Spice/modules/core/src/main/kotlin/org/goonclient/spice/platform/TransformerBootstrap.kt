package org.goonclient.spice.platform

import org.goonclient.spice.patcher.lwjgl.EssentialGlobalMouseOverrideTransformer
import org.goonclient.spice.patcher.lwjgl.LwjglTransformer
import org.goonclient.spice.platform.api.Transformer

fun bootstrapTransformer(transformer: Transformer) {
    transformer.appendToClassPath(LwjglTransformer.provider.url)
    transformer.addTransformer(EssentialGlobalMouseOverrideTransformer)
}
