package org.goonclient.goonhitbox.config

import org.goonclient.compose.render.GoonColor

// Held by HitboxCategory and bound to the GoonConfig tree in ModConfig so these fields track live edits
class HitboxConfig {
    companion object {
        const val NORMAL = 0
        const val DASHED = 1

        // Vanilla line width in framebuffer pixels which is what one thickness unit draws
        const val VANILLA_WIDTH = 2.5f
    }

    // 0 Always 1 Toggled 2 Hovered 3 Never
    var showCondition = 0

    var showGrounded = true

    var override = false

    var lineMode = NORMAL
    var dashFactor = 10

    var drawOverEntity = false

    var hoverColor = false

    var iframeColor = false

    var showSide = false
    var sideColor: GoonColor = GoonColor.rgba(255, 255, 255, 63)
    var sideHoverColor: GoonColor = GoonColor.rgba(255, 255, 255, 63)
    var sideIframeColor: GoonColor = GoonColor.rgba(255, 85, 85, 63)

    var showOutline = true
    var outlineColor: GoonColor = GoonColor.rgba(255, 255, 255, 255)
    var outlineHoverColor: GoonColor = GoonColor.rgba(255, 255, 255, 255)
    var outlineIframeColor: GoonColor = GoonColor.rgba(255, 85, 85, 255)
    var outlineThickness = 1f

    var showEyeHeight = true
    var eyeHeightColor: GoonColor = GoonColor.rgba(255, 0, 0, 255)
    var eyeHeightHoverColor: GoonColor = GoonColor.rgba(255, 0, 0, 255)
    var eyeHeightIframeColor: GoonColor = GoonColor.rgba(255, 85, 85, 255)
    var eyeHeightThickness = 1f

    var showViewRay = true
    var viewRayColor: GoonColor = GoonColor.rgba(0, 0, 255, 255)
    var viewRayHoverColor: GoonColor = GoonColor.rgba(0, 0, 255, 255)
    var viewRayIframeColor: GoonColor = GoonColor.rgba(255, 85, 85, 255)
    var viewRayThickness = 1f

    @JvmField var sideArgb = 0
    @JvmField var sideHoverArgb = 0
    @JvmField var sideIframeArgb = 0
    @JvmField var outlineArgb = 0
    @JvmField var outlineHoverArgb = 0
    @JvmField var outlineIframeArgb = 0
    @JvmField var eyeHeightArgb = 0
    @JvmField var eyeHeightHoverArgb = 0
    @JvmField var eyeHeightIframeArgb = 0
    @JvmField var viewRayArgb = 0
    @JvmField var viewRayHoverArgb = 0
    @JvmField var viewRayIframeArgb = 0

    fun copyVisualsFrom(other: HitboxConfig) {
        fun GoonColor.copy() = withChroma(chroma)
        lineMode = other.lineMode
        dashFactor = other.dashFactor
        drawOverEntity = other.drawOverEntity
        hoverColor = other.hoverColor
        iframeColor = other.iframeColor
        showSide = other.showSide
        sideColor = other.sideColor.copy()
        sideHoverColor = other.sideHoverColor.copy()
        sideIframeColor = other.sideIframeColor.copy()
        showOutline = other.showOutline
        outlineColor = other.outlineColor.copy()
        outlineHoverColor = other.outlineHoverColor.copy()
        outlineIframeColor = other.outlineIframeColor.copy()
        outlineThickness = other.outlineThickness
        showEyeHeight = other.showEyeHeight
        eyeHeightColor = other.eyeHeightColor.copy()
        eyeHeightHoverColor = other.eyeHeightHoverColor.copy()
        eyeHeightIframeColor = other.eyeHeightIframeColor.copy()
        eyeHeightThickness = other.eyeHeightThickness
        showViewRay = other.showViewRay
        viewRayColor = other.viewRayColor.copy()
        viewRayHoverColor = other.viewRayHoverColor.copy()
        viewRayIframeColor = other.viewRayIframeColor.copy()
        viewRayThickness = other.viewRayThickness
    }

    fun resolveColors() {
        if (showSide) {
            sideArgb = sideColor.argb
            if (hoverColor) sideHoverArgb = sideHoverColor.argb
            if (iframeColor) sideIframeArgb = sideIframeColor.argb
        }
        if (showOutline) {
            outlineArgb = outlineColor.argb
            if (hoverColor) outlineHoverArgb = outlineHoverColor.argb
            if (iframeColor) outlineIframeArgb = outlineIframeColor.argb
        }
        if (showEyeHeight) {
            eyeHeightArgb = eyeHeightColor.argb
            if (hoverColor) eyeHeightHoverArgb = eyeHeightHoverColor.argb
            if (iframeColor) eyeHeightIframeArgb = eyeHeightIframeColor.argb
        }
        if (showViewRay) {
            viewRayArgb = viewRayColor.argb
            if (hoverColor) viewRayHoverArgb = viewRayHoverColor.argb
            if (iframeColor) viewRayIframeArgb = viewRayIframeColor.argb
        }
    }
}
