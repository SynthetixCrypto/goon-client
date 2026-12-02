package org.goonclient.crosshair

import net.fabricmc.api.ClientModInitializer
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.goonclient.crosshair.config.ModConfig
import org.goonclient.goonconfig.api.event.v1.EventManager
import org.goonclient.goonconfig.api.event.v1.events.TickEvent

object GoonCrosshair : ClientModInitializer {
    const val NAME = "GoonCrosshair"

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(NAME)

    override fun onInitializeClient() {
        ModConfig.preload()
        EventManager.register(TickEvent.End::class.java, Runnable(Compat::tick))
    }
}
