package org.goonclient.goonblur.client.blur

import org.goonclient.goonblur.client.GoonBlurConfig
import org.goonclient.goonblur.client.compat.IrisCompat

object BlurSettings {
    @JvmStatic
    val velocityBuffer: Boolean
        get() = GoonBlurConfig.velocityBuffer && !IrisCompat.shadersActive
}
