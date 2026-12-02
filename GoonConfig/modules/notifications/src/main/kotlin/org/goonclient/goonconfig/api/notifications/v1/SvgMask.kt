package org.goonclient.goonconfig.api.notifications.v1

import org.goonclient.compose.render.GoonBitmap
import org.jetbrains.annotations.ApiStatus
import java.util.concurrent.ConcurrentHashMap

@ApiStatus.Internal
public object SvgMask {
    private val cache = ConcurrentHashMap<String, Optional>()

    private class Optional(val bitmap: GoonBitmap?)

    public fun get(resourcePath: String, pixelSize: Int, tint: Int? = null): GoonBitmap? {
        val size = pixelSize.coerceIn(1, 2048)
        return cache.getOrPut("$resourcePath@$size@$tint") {
            Optional(readResource(resourcePath)?.let { rasterize(String(it), size, tint) })
        }.bitmap
    }

    /** Renders [svg] so its longer side is [size] pixels; [tint] replaces every colour while keeping coverage */
    public fun rasterize(svg: String, size: Int, tint: Int? = null): GoonBitmap? =
        runCatching { SvgCanvas.rasterize(svg, size, tint) }.getOrNull()

    public fun parsePath(d: String): List<FloatArray> = SvgPath.parse(d).flatten(0.001f).map { it.pts }

    private fun readResource(path: String): ByteArray? {
        val loaders = listOf(SvgMask::class.java.classLoader, Thread.currentThread().contextClassLoader)
        for (loader in loaders) {
            val stream = loader?.getResourceAsStream(path.removePrefix("/")) ?: SvgMask::class.java.getResourceAsStream(path)
            if (stream != null) return stream.use { it.readBytes() }
        }
        return null
    }
}
