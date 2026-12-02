package org.goonclient.compose.layout

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.goonclient.compose.node.GoonNode

class GoonLayoutEngineTest {
    private fun node(w: GoonSize, h: GoonSize, vararg kids: GoonNode): GoonNode = GoonNode().apply {
        style.width = w
        style.height = h
        for (k in kids) {
            children.add(k)
            k.parent = this
        }
    }

    @Test
    fun defaultBoundsDoNotReportLayoutChange() {
        assertFalse(GoonLayoutStyle().layoutDiffers())
    }

    @Test
    fun fitContentScalesOverflowInFixedBox() {
        val box = node(GoonSize.Px(100f), GoonSize.Px(100f), node(GoonSize.Px(200f), GoonSize.Px(50f)))
        box.style.fitContent = true
        GoonLayoutEngine.layout(box, 500f, 500f)
        assertEquals(100f, box.width)
        assertEquals(0.5f, box.contentScale)
    }

    @Test
    fun fitContentScalesWrapClampedByMax() {
        val box = node(GoonSize.Wrap, GoonSize.Wrap, node(GoonSize.Px(200f), GoonSize.Px(50f)))
        box.style.maxWidth = 100f
        box.style.fitContent = true
        GoonLayoutEngine.layout(box, 500f, 500f)
        assertEquals(100f, box.width)
        assertEquals(50f, box.height)
        assertEquals(0.5f, box.contentScale)
    }

    @Test
    fun fitContentKeepsScaleWhenContentFits() {
        val box = node(GoonSize.Px(100f), GoonSize.Px(100f), node(GoonSize.Px(40f), GoonSize.Px(40f)))
        box.style.fitContent = true
        GoonLayoutEngine.layout(box, 500f, 500f)
        assertEquals(1f, box.contentScale)
    }
}
