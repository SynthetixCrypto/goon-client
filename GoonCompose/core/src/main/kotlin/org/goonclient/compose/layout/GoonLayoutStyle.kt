package org.goonclient.compose.layout

import org.goonclient.compose.node.GoonNode
import org.goonclient.compose.render.GoonColor

public enum class LayoutType { Box, Row, Column }

public class GoonLayoutStyle {
    internal var owner: GoonNode? = null
    internal var pending: Boolean = false

    public var width: GoonSize = GoonSize.Wrap
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var height: GoonSize = GoonSize.Wrap
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var minWidth: Float = Float.NaN
        set(value) { if (!field.equals(value)) { beforeLayoutChange(); field = value } }
    public var maxWidth: Float = Float.NaN
        set(value) { if (!field.equals(value)) { beforeLayoutChange(); field = value } }
    public var minHeight: Float = Float.NaN
        set(value) { if (!field.equals(value)) { beforeLayoutChange(); field = value } }
    public var maxHeight: Float = Float.NaN
        set(value) { if (!field.equals(value)) { beforeLayoutChange(); field = value } }
    public var fitContent: Boolean = false
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var align: GoonAlign = GoonAlign.TopLeft
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var padding: GoonInsets = GoonInsets()
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var margin: GoonInsets = GoonInsets()
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var positionMode: GoonPositionMode = GoonPositionMode.Relative
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var x: Float = 0f
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var y: Float = 0f
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var gap: Float = 0f
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var layoutType: LayoutType = LayoutType.Box
        set(value) { if (field != value) { beforeLayoutChange(); field = value } }
    public var background: GoonColor = GoonColor.TRANSPARENT
    public var radius: Float = 0f
    public var borderColor: GoonColor = GoonColor.TRANSPARENT
    public var borderWidth: Float = 0f
    public var clipToBounds: Boolean = false
    public var alpha: Float = 1f
    public var fade: (() -> Float)? = null
    public var tag: Any? = null

    private var laidWidth: GoonSize = GoonSize.Wrap
    private var laidHeight: GoonSize = GoonSize.Wrap
    private var laidMinWidth: Float = Float.NaN
    private var laidMaxWidth: Float = Float.NaN
    private var laidMinHeight: Float = Float.NaN
    private var laidMaxHeight: Float = Float.NaN
    private var laidFitContent: Boolean = false
    private var laidAlign: GoonAlign = GoonAlign.TopLeft
    private var laidPadding: GoonInsets = padding
    private var laidMargin: GoonInsets = margin
    private var laidPositionMode: GoonPositionMode = GoonPositionMode.Relative
    private var laidX: Float = 0f
    private var laidY: Float = 0f
    private var laidGap: Float = 0f
    private var laidLayoutType: LayoutType = LayoutType.Box

    private fun beforeLayoutChange() {
        if (pending) return
        val tracker = owner?.tracker ?: return
        pending = true
        laidWidth = width
        laidHeight = height
        laidMinWidth = minWidth
        laidMaxWidth = maxWidth
        laidMinHeight = minHeight
        laidMaxHeight = maxHeight
        laidFitContent = fitContent
        laidAlign = align
        laidPadding = padding
        laidMargin = margin
        laidPositionMode = positionMode
        laidX = x
        laidY = y
        laidGap = gap
        laidLayoutType = layoutType
        tracker.pendingStyles.add(this)
    }

    internal fun layoutDiffers(): Boolean =
        laidWidth != width || laidHeight != height || !laidMinWidth.equals(minWidth) || !laidMaxWidth.equals(maxWidth) ||
            !laidMinHeight.equals(minHeight) || !laidMaxHeight.equals(maxHeight) || laidFitContent != fitContent || laidAlign != align || laidPadding != padding ||
            laidMargin != margin || laidPositionMode != positionMode || laidX != x || laidY != y ||
            laidGap != gap || laidLayoutType != layoutType
}
