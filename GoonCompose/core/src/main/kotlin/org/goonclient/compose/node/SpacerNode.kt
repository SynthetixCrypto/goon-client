package org.goonclient.compose.node

import org.goonclient.compose.render.RenderContext

public class SpacerNode : GoonNode() {
    override val tracksChanges: Boolean get() = true

    override fun render(ctx: RenderContext) {}
}
