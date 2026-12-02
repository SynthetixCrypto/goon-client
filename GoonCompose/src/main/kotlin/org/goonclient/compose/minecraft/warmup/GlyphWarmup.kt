package org.goonclient.compose.minecraft.warmup

import kotlin.math.roundToInt
import org.goonclient.compose.render.FontManager
import org.goonclient.compose.render.GoonFont
import org.goonclient.compose.render.GoonGlyphPage

internal object GlyphWarmup {
    private const val FIRST = ' '
    private const val LAST = '~'

    fun run(density: Float): Int {
        val face = GoonGlyphPage.rasterizer?.face(FontManager.DEFAULT_KEY) ?: return 0
        val profile = WarmupProfile.current
        val sizes = profile.glyphSizes
        val phases = if (profile.allSubpixelPhases) GoonGlyphPage.SUBPIXELS else 1
        val ascii = (FIRST..LAST).joinToString("")
        for (size in sizes) GoonFont(FontManager.DEFAULT_KEY, size * density).measureTextWidth(ascii)
        var count = 0
        for (size in sizes) {
            val bucket = (size * density * 4f).roundToInt()
            for (c in FIRST..LAST) {
                val id = face.glyph(c.code)
                for (phase in 0 until phases) GoonGlyphPage.prerasterize(face, bucket, id, phase)
                count += phases
            }
        }
        return count
    }
}
