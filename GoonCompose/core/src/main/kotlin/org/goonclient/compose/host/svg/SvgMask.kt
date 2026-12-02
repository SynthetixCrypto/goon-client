package org.goonclient.compose.host.svg

import org.goonclient.compose.render.GoonBitmap

internal object SvgMask {
    fun rasterize(svg: String, size: Int, tint: Int? = null): GoonBitmap? =
        runCatching { SvgCanvas.rasterize(svg, size, tint) }.getOrNull()
}
