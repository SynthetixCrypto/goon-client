package org.goonclient.goonweather.client

import org.goonclient.goonweather.client.realtime.RealWeatherHandler

object GoonWeatherClient {
    fun initialize() {
        GoonWeatherConfig.preload()
        RealWeatherHandler.initialize()
    }
}
