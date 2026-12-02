@file:OptIn(InternalComposeUiApi::class)

package org.goonclient.compose.backend

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.graphics.platform.PlatformGraphicsRegistry
import androidx.compose.ui.text.platform.PlatformTextRegistry

public object GoonCompose {
    private var installed = false

    @JvmStatic
    @Synchronized
    public fun install() {
        if (installed) return
        installed = true
        PlatformGraphicsRegistry.register(GoonGraphics)
        PlatformTextRegistry.register(GoonText)
    }
}
