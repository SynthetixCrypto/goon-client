package org.goonclient.evergreenhud.client.hud.item

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import net.minecraft.world.item.ItemStack
import org.goonclient.compose.composables.NodeBox
import org.goonclient.compose.composables.GoonModifier
import org.goonclient.compose.composables.absoluteAt
import org.goonclient.compose.composables.size
import org.goonclient.compose.minecraft.mc.NodeMcItemIcon

const val ITEM_SIZE = 16f

@Composable
fun ItemIcon(
    stack: ItemStack,
    size: Float = ITEM_SIZE,
    decorations: Boolean = true,
    countOverride: String? = null,
    modifier: GoonModifier = GoonModifier,
) = NodeMcItemIcon(stack, size, modifier, decorations, countOverride)

class ItemGridSlot(val index: Int, val x: Float, val y: Float, val stack: ItemStack)

@Composable
fun ItemGrid(
    slots: List<ItemGridSlot>,
    width: Float,
    height: Float,
    size: Float = ITEM_SIZE,
    decorations: Boolean = true,
) {
    if (slots.isEmpty()) return
    NodeBox(GoonModifier.size(width, height)) {
        for (slot in slots) {
            key(slot.index) {
                NodeMcItemIcon(
                    slot.stack,
                    size,
                    modifier = GoonModifier.absoluteAt(slot.x, slot.y),
                    decorations = decorations,
                )
            }
        }
    }
}

inline fun <T> whenItemsReady(fallback: T, block: () -> T): T = try {
    block()
} catch (throwable: Throwable) {
    fallback
}
