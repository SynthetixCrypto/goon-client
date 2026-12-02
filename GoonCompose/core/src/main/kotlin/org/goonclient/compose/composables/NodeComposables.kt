@file:OptIn(ExperimentalVersionOverloading::class)

package org.goonclient.compose.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ComposeNode
import org.goonclient.compose.layout.LayoutType
import org.goonclient.compose.layout.GoonSize
import org.goonclient.compose.node.BaseNode
import org.goonclient.compose.node.CanvasNode
import org.goonclient.compose.node.ImageNode
import org.goonclient.compose.node.SpacerNode
import org.goonclient.compose.node.TextNode
import org.goonclient.compose.render.GoonBitmap
import org.goonclient.compose.render.GoonColor
import org.goonclient.compose.render.RenderContext
import org.goonclient.compose.runtime.NodeApplier

public typealias NodeModifier = GoonModifier

@Composable
public fun NodeBox(
    modifier: NodeModifier = NodeModifier,
    content: @Composable () -> Unit = {},
) {
    ComposeNode<BaseNode, NodeApplier>(
        factory = { BaseNode().also { it.style.layoutType = LayoutType.Box } },
        update = { set(modifier) { modifier.applyTo(style) } },
        content = content,
    )
}

@Composable
public fun NodeImage(
    modifier: NodeModifier = NodeModifier,
    image: GoonBitmap,
) {
    ComposeNode<ImageNode, NodeApplier>(
        factory = { ImageNode(image).also { it.style.layoutType = LayoutType.Box; it.remeasure() } },
        update = {
            set(modifier) { modifier.applyTo(style) }
            set(image) { setImage(it) }
        },
    )
}

@Composable
public fun NodeRow(
    gap: Float = 0f,
    modifier: NodeModifier = NodeModifier,
    content: @Composable () -> Unit = {},
) {
    ComposeNode<BaseNode, NodeApplier>(
        factory = { BaseNode().also { it.style.layoutType = LayoutType.Row } },
        update = {
            set(gap) { style.gap = it }
            set(modifier) { modifier.applyTo(style) }
        },
        content = content,
    )
}

@Composable
public fun NodeColumn(
    gap: Float = 0f,
    modifier: NodeModifier = NodeModifier,
    content: @Composable () -> Unit = {},
) {
    ComposeNode<BaseNode, NodeApplier>(
        factory = { BaseNode().also { it.style.layoutType = LayoutType.Column } },
        update = {
            set(gap) { style.gap = it }
            set(modifier) { modifier.applyTo(style) }
        },
        content = content,
    )
}

@Composable
public fun NodeText(
    text: String,
    color: GoonColor = GoonColor.WHITE,
    fontSize: Float = 12f,
    shadow: Boolean = false,
    shadowColor: GoonColor = GoonColor(0x80000000.toInt()),
    shadowOffset: Float = 1f,
    font: String? = null,
    modifier: NodeModifier = NodeModifier,
) {
    ComposeNode<TextNode, NodeApplier>(
        factory = { TextNode() },
        update = {
            set(text) { this.text = it }
            set(fontSize) { this.fontSize = it }
            set(color) { this.color = it }
            set(shadow) { this.shadow = it }
            set(shadowColor) { this.shadowColor = it }
            set(shadowOffset) { this.shadowOffset = it }
            set(font) { this.fontName = it }
            set(modifier) { modifier.applyTo(style) }
        },
    )
}

@Composable
public fun NodeSpacer(width: Float = 0f, height: Float = 0f) {
    ComposeNode<SpacerNode, NodeApplier>(
        factory = { SpacerNode() },
        update = {
            set(width) { style.width = GoonSize.Px(it) }
            set(height) { style.height = GoonSize.Px(it) }
        },
    )
}

@Composable
public fun NodeCanvas(
    modifier: NodeModifier,
    @IntroducedAt("1.6.0") live: Boolean = false,
    onDraw: RenderContext.(x: Float, y: Float, width: Float, height: Float) -> Unit,
) {
    ComposeNode<CanvasNode, NodeApplier>(
        factory = { CanvasNode() },
        update = {
            set(live) { this.live = it }
            set(modifier) { modifier.applyTo(style) }
            set(onDraw) { this.onDraw = it }
        },
    )
}

@Composable
public fun NodeRect(
    color: GoonColor,
    modifier: NodeModifier = NodeModifier,
) {
    ComposeNode<BaseNode, NodeApplier>(
        factory = { BaseNode().also { it.style.layoutType = LayoutType.Box } },
        update = {
            set(modifier) { modifier.applyTo(style); style.background = color }
            set(color) { style.background = it }
        },
    )
}
