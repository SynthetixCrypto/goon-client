package org.goonclient.goonweather

import net.fabricmc.api.ClientModInitializer
import org.goonclient.goonweather.client.GoonWeatherClient

class GoonWeatherEntrypoint : ClientModInitializer {

    override fun onInitializeClient() {
        GoonWeatherClient.initialize()
    }
}
