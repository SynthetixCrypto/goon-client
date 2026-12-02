package org.goonclient.evergreenhud.client.utils

import org.goonclient.compose.render.GoonColor

private val QUALITY_STOPS = listOf(
    GoonColor(0xFF1B7F3B.toInt()),
    GoonColor(0xFF55DD55.toInt()),
    GoonColor(0xFFFFD24A.toInt()),
    GoonColor(0xFFFF5555.toInt()),
)

fun qualityColor(quality: Float): GoonColor {
    val position = (1f - quality.coerceIn(0f, 1f)) * (QUALITY_STOPS.size - 1)
    val index = position.toInt().coerceAtMost(QUALITY_STOPS.size - 2)
    return QUALITY_STOPS[index].lerp(QUALITY_STOPS[index + 1], position - index)
}

fun quality(value: Float, worst: Float, best: Float): Float {
    if (worst == best) return if (value == best) 1f else 0f
    return ((value - worst) / (best - worst)).coerceIn(0f, 1f)
}
