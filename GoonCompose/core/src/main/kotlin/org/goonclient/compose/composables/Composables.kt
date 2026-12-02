@file:OptIn(ExperimentalVersionOverloading::class)

package org.goonclient.compose.composables

import androidx.compose.runtime.Composable
import org.goonclient.compose.render.GoonBitmap
import org.goonclient.compose.render.GoonColor
import org.goonclient.compose.render.RenderContext

@Deprecated(
    "Use NodeBox",
    ReplaceWith("NodeBox(modifier, content)", "org.goonclient.compose.composables.NodeBox"),
)
@Composable
public fun GoonBox(
    modifier: GoonModifier = GoonModifier,
    content: @Composable () -> Unit = {},
) {
    NodeBox(modifier, content)
}

@Deprecated(
    "Use NodeImage",
    ReplaceWith("NodeImage(modifier, image)", "org.goonclient.compose.composables.NodeImage"),
)
@Composable
public fun GoonImage(
    modifier: GoonModifier = GoonModifier,
    image: GoonBitmap,
) {
    NodeImage(modifier, image)
}

@Deprecated(
    "Use NodeRow",
    ReplaceWith("NodeRow(gap, modifier, content)", "org.goonclient.compose.composables.NodeRow"),
)
@Composable
public fun GoonRow(
    gap: Float = 0f,
    modifier: GoonModifier = GoonModifier,
    content: @Composable () -> Unit = {},
) {
    NodeRow(gap, modifier, content)
}

@Deprecated(
    "Use NodeColumn",
    ReplaceWith("NodeColumn(gap, modifier, content)", "org.goonclient.compose.composables.NodeColumn"),
)
@Composable
public fun GoonColumn(
    gap: Float = 0f,
    modifier: GoonModifier = GoonModifier,
    content: @Composable () -> Unit = {},
) {
    NodeColumn(gap, modifier, content)
}

@Deprecated(
    "Use NodeText",
    ReplaceWith(
        "NodeText(text, color, fontSize, shadow, shadowColor, shadowOffset, font, modifier)",
        "org.goonclient.compose.composables.NodeText",
    ),
)
@Composable
public fun GoonText(
    text: String,
    color: GoonColor = GoonColor.WHITE,
    fontSize: Float = 12f,
    shadow: Boolean = false,
    shadowColor: GoonColor = GoonColor(0x80000000.toInt()),
    shadowOffset: Float = 1f,
    font: String? = null,
    modifier: GoonModifier = GoonModifier,
) {
    NodeText(text, color, fontSize, shadow, shadowColor, shadowOffset, font, modifier)
}

@Deprecated(
    "Use NodeMcText",
    ReplaceWith("NodeMcText(text, color, shadow, scale, modifier, literal)", "org.goonclient.compose.composables.NodeMcText"),
)
@Composable
public fun PolyMcText(
    text: String,
    color: GoonColor = GoonColor.WHITE,
    shadow: Boolean = true,
    scale: Float = 1f,
    modifier: GoonModifier = GoonModifier,
    @IntroducedAt("1.8.0") literal: Boolean = false,
) {
    NodeMcText(text, null, color, shadow, scale, modifier, literal)
}

@Deprecated(
    "Use NodeMcText",
    ReplaceWith("NodeMcText(text, outlineColor, color, shadow, scale, modifier, literal)", "org.goonclient.compose.composables.NodeMcText"),
)
@Composable
public fun PolyMcText(
    text: String,
    outlineColor: GoonColor?,
    color: GoonColor = GoonColor.WHITE,
    shadow: Boolean = true,
    scale: Float = 1f,
    modifier: GoonModifier = GoonModifier,
    @IntroducedAt("1.8.0") literal: Boolean = false,
) {
    NodeMcText(text, outlineColor, color, shadow, scale, modifier, literal)
}

@Deprecated(
    "Use NodeMcText",
    ReplaceWith("NodeMcText(text, outlineColor, color, shadow, scale, modifier, literal)", "org.goonclient.compose.composables.NodeMcText"),
)
@Composable
public fun PolyMcText(
    text: () -> String,
    outlineColor: GoonColor?,
    color: GoonColor = GoonColor.WHITE,
    shadow: Boolean = true,
    scale: Float = 1f,
    modifier: GoonModifier = GoonModifier,
    @IntroducedAt("1.8.0") literal: Boolean = false,
) {
    NodeMcText(text, outlineColor, color, shadow, scale, modifier, literal)
}

@Deprecated(
    "Use NodeSpacer",
    ReplaceWith("NodeSpacer(width, height)", "org.goonclient.compose.composables.NodeSpacer"),
)
@Composable
public fun GoonSpacer(width: Float = 0f, height: Float = 0f) {
    NodeSpacer(width, height)
}

@Deprecated(
    "Use NodeCanvas",
    ReplaceWith("NodeCanvas(modifier, live, onDraw)", "org.goonclient.compose.composables.NodeCanvas"),
)
@Composable
public fun GoonCanvas(
    modifier: GoonModifier,
    @IntroducedAt("1.6.0") live: Boolean = false,
    onDraw: RenderContext.(x: Float, y: Float, width: Float, height: Float) -> Unit,
) {
    NodeCanvas(modifier, live, onDraw)
}

@Deprecated(
    "Use NodeRect",
    ReplaceWith("NodeRect(color, modifier)", "org.goonclient.compose.composables.NodeRect"),
)
@Composable
public fun GoonRect(
    color: GoonColor,
    modifier: GoonModifier = GoonModifier,
) {
    NodeRect(color, modifier)
}
