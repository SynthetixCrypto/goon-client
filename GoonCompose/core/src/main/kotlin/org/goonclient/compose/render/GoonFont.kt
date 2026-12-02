package org.goonclient.compose.render

import org.goonclient.compose.text.McFonts

public data class GoonFont(val name: String, val size: Float) {
    public class Metrics @JvmOverloads constructor(
        public val ascent: Float, public val descent: Float, public val leading: Float, public val underlinePosition: Float, public val underlineThickness: Float,
        public val strikeoutPosition: Float = ascent / 3f, public val strikeoutThickness: Float = underlineThickness,
    ) {
        public val spacing: Float get() = descent - ascent + leading
    }

    public interface Engine {
        public fun measureTextWidth(font: GoonFont, text: String): Float
        public fun metrics(font: GoonFont): Metrics
    }

    private var cachedMetrics: Metrics? = null
    private var metricsRevision = -1

    val metrics: Metrics
        get() {
            val revision = FontManager.revision
            cachedMetrics?.let { if (metricsRevision == revision) return it }
            return (if (McFonts.isMinecraft(name)) McFonts.metrics(this) else engine.metrics(this)).also { cachedMetrics = it; metricsRevision = revision }
        }

    public fun measureTextWidth(text: String): Float = if (McFonts.isMinecraft(name)) McFonts.width(this, text) else engine.measureTextWidth(this, text)

    public companion object {
        @JvmStatic
        public fun default(size: Float): GoonFont = GoonFont(FontManager.DEFAULT_KEY, size)

        @JvmStatic
        public var engine: Engine = object : Engine {
            override fun measureTextWidth(font: GoonFont, text: String) = error("GoonFont.engine is not installed")
            override fun metrics(font: GoonFont) = error("GoonFont.engine is not installed")
        }
    }

}
