package org.goonclient.compose.layout

public data class GoonInsets(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 0f,
    val bottom: Float = 0f
) {
    val horizontal: Float get() = left + right
    val vertical: Float get() = top + bottom
}

public fun GoonInsets(all: Float): GoonInsets = GoonInsets(all, all, all, all)
public fun GoonInsets(horizontal: Float, vertical: Float): GoonInsets = GoonInsets(horizontal, vertical, horizontal, vertical)
