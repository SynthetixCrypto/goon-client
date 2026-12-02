package org.goonclient.goontime.client

import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import org.goonclient.goontime.client.realtime.RealTimeHandler
import org.goonclient.goontime.realTimeToGameTime

object GoonTimeClient {
    @JvmStatic
    val currentTime: Long
        get() = if (GoonTimeConfig.isIrlTime) {
            RealTimeHandler.currentTime?.realTimeToGameTime() ?: NO_TIME
        } else if (GoonTimeConfig.fastTime) {
            (System.currentTimeMillis() * 0.02 * GoonTimeConfig.fastSpeed % 24000).toLong()
        } else {
            GoonTimeConfig.time.realTimeToGameTime()
        }

    const val NO_TIME = -1L

    private var overriding = false

    @JvmStatic
    val shouldOverride: Boolean
        get() = overriding && GoonTimeConfig.isEnabled

    @JvmStatic
    fun overriding(original: Operation<Void>, vararg args: Any?) {
        val previous = overriding
        overriding = true
        try {
            original.call(*args)
        } finally {
            overriding = previous
        }
    }

    @JvmStatic
    fun adjustTicks(ticks: Long): Long {
        val time = currentTime
        return if (time == NO_TIME) ticks else ticks - Math.floorMod(ticks, 24000L) + Math.floorMod(time, 24000L)
    }

    fun initialize() {
        GoonTimeConfig.preload()
        RealTimeHandler.initialize()
    }
}
