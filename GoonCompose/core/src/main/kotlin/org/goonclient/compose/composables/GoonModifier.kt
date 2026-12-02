package org.goonclient.compose.composables

import org.goonclient.compose.layout.*
import org.goonclient.compose.render.GoonColor

private val NO_INSETS = GoonInsets()

public open class GoonModifier internal constructor(
    internal val key: List<Any?>?,
    internal val block: GoonLayoutStyle.() -> Unit,
) {
    internal constructor(block: GoonLayoutStyle.() -> Unit) : this(null, block)

    public fun then(other: GoonModifier): GoonModifier {
        val a = key
        val b = other.key
        return GoonModifier(if (a != null && b != null) a + b else null) { block(); other.block(this) }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        val k = key ?: return false
        return other is GoonModifier && k == other.key
    }

    override fun hashCode(): Int = key?.hashCode() ?: System.identityHashCode(this)

    public fun applyTo(style: GoonLayoutStyle) {
        val lt = style.layoutType
        val g = style.gap
        style.width = GoonSize.Wrap
        style.height = GoonSize.Wrap
        style.minWidth = Float.NaN
        style.maxWidth = Float.NaN
        style.minHeight = Float.NaN
        style.maxHeight = Float.NaN
        style.fitContent = false
        style.align = GoonAlign.TopLeft
        style.padding = NO_INSETS
        style.margin = NO_INSETS
        style.positionMode = GoonPositionMode.Relative
        style.x = 0f
        style.y = 0f
        style.background = GoonColor.TRANSPARENT
        style.radius = 0f
        style.borderColor = GoonColor.TRANSPARENT
        style.borderWidth = 0f
        style.clipToBounds = false
        style.alpha = 1f
        style.fade = null
        style.tag = null
        style.layoutType = lt
        style.gap = g
        style.block()
    }

    public companion object : GoonModifier(emptyList(), {})
}

public fun GoonModifier.size(w: Float, h: Float): GoonModifier = op("size", w, h) { width = GoonSize.Px(w); height = GoonSize.Px(h) }
public fun GoonModifier.size(w: GoonSize, h: GoonSize): GoonModifier = op("size", w, h) { width = w; height = h }
public fun GoonModifier.width(w: Float): GoonModifier = op("width", w) { width = GoonSize.Px(w) }
public fun GoonModifier.width(w: GoonSize): GoonModifier = op("width", w) { width = w }
public fun GoonModifier.height(h: Float): GoonModifier = op("height", h) { height = GoonSize.Px(h) }
public fun GoonModifier.height(h: GoonSize): GoonModifier = op("height", h) { height = h }
public fun GoonModifier.widthIn(min: Float = Float.NaN, max: Float = Float.NaN): GoonModifier = op("widthIn", min, max) { minWidth = min; maxWidth = max }
public fun GoonModifier.heightIn(min: Float = Float.NaN, max: Float = Float.NaN): GoonModifier = op("heightIn", min, max) { minHeight = min; maxHeight = max }
public fun GoonModifier.fitContent(): GoonModifier = op("fitContent") { fitContent = true }
public fun GoonModifier.fillWidth(): GoonModifier = op("fillWidth") { width = GoonSize.Fill }
public fun GoonModifier.fillHeight(): GoonModifier = op("fillHeight") { height = GoonSize.Fill }
public fun GoonModifier.fill(): GoonModifier = op("fill") { width = GoonSize.Fill; height = GoonSize.Fill }
public fun GoonModifier.wrapWidth(): GoonModifier = op("wrapWidth") { width = GoonSize.Wrap }
public fun GoonModifier.wrapHeight(): GoonModifier = op("wrapHeight") { height = GoonSize.Wrap }

public fun GoonModifier.padding(all: Float): GoonModifier = op("padding", all) { padding = GoonInsets(all) }
public fun GoonModifier.padding(horizontal: Float = 0f, vertical: Float = 0f): GoonModifier = op("padding", horizontal, vertical) { padding = GoonInsets(horizontal, vertical) }
public fun GoonModifier.padding(left: Float = 0f, top: Float = 0f, right: Float = 0f, bottom: Float = 0f): GoonModifier = op("padding", left, top, right, bottom) { padding = GoonInsets(left, top, right, bottom) }
public fun GoonModifier.padding(insets: GoonInsets): GoonModifier = op("padding", insets) { padding = insets }

public fun GoonModifier.margin(all: Float): GoonModifier = op("margin", all) { margin = GoonInsets(all) }
public fun GoonModifier.margin(horizontal: Float = 0f, vertical: Float = 0f): GoonModifier = op("margin", horizontal, vertical) { margin = GoonInsets(horizontal, vertical) }
public fun GoonModifier.margin(left: Float = 0f, top: Float = 0f, right: Float = 0f, bottom: Float = 0f): GoonModifier = op("margin", left, top, right, bottom) { margin = GoonInsets(left, top, right, bottom) }
public fun GoonModifier.margin(insets: GoonInsets): GoonModifier = op("margin", insets) { margin = insets }

public fun GoonModifier.background(color: GoonColor, radius: Float = 0f): GoonModifier = op("background", color, radius) { background = color; this.radius = radius }
public fun GoonModifier.border(color: GoonColor, width: Float = 1f, radius: Float = 0f): GoonModifier = op("border", color, width, radius) { borderColor = color; borderWidth = width; if (radius > 0f) this.radius = radius }
public fun GoonModifier.radius(r: Float): GoonModifier = op("radius", r) { radius = r }
public fun GoonModifier.clip(radius: Float = 0f): GoonModifier = op("clip", radius) { clipToBounds = true; if (radius > 0f) this.radius = radius }
public fun GoonModifier.alpha(a: Float): GoonModifier = op("alpha", a) { alpha = a }
public fun GoonModifier.fade(alpha: (() -> Float)?): GoonModifier = op("fade", alpha) { fade = alpha }
public fun GoonModifier.align(a: GoonAlign): GoonModifier = op("align", a) { align = a }

public fun GoonModifier.tag(value: Any?): GoonModifier = op("tag", value) { tag = value }

public fun GoonModifier.absoluteAt(x: Float, y: Float): GoonModifier = op("absoluteAt", x, y) {
    positionMode = GoonPositionMode.Absolute
    this.x = x
    this.y = y
}

private fun GoonModifier.op(vararg key: Any?, block: GoonLayoutStyle.() -> Unit): GoonModifier =
    then(GoonModifier(listOf(key.asList()), block))
