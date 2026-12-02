package org.goonclient.evergreenhud.client.hud

import org.goonclient.evergreenhud.client.utils.CachedTextHud
import org.goonclient.evergreenhud.client.utils.fastRemoveIfReversed
import org.goonclient.goonconfig.api.config.v1.annotations.Slider
import org.goonclient.goonconfig.api.event.v1.eventHandler
import org.goonclient.goonconfig.api.event.v1.events.PlaceBlockEvent
import org.goonclient.goonconfig.api.hud.v1.TextHud
import org.goonclient.goonconfig.utils.v1.dsl.mc
import kotlin.time.Duration.Companion.milliseconds

class PlaceCountHud : CachedTextHud(
    title = "Block Place Count",
    category = Category.COMBAT,
    prefix = "Blocks: ",
) {

    @Slider(title = "Interval (ms)", min = 500F, max = 3000F)
    var interval = 1000

    private val blockCount: ArrayList<Long> = ArrayList()

    override fun setup() {
        super.setup()

        if (isReal) {
            eventHandler { event: PlaceBlockEvent ->
                if (event.getPlayer<Any>() == mc.player) {
                    blockCount.add(System.nanoTime())
                    updateAndRecalculate()
                }
            }
        }
    }

    override fun getText(): String {
        if (!isReal) return "7/s"
        val time = System.nanoTime()
        val max = interval * 1_000_000L
        blockCount.fastRemoveIfReversed { time - it > max }
        return blockCount.size.toString() + "/s"
    }

    override fun updateFrequency(): Long {
        return 50.milliseconds.inWholeNanoseconds
    }

}
