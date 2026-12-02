package org.goonclient.colorsaturation

import net.fabricmc.api.ClientModInitializer
import org.goonclient.colorsaturation.client.ColorSaturationClient

class ColorSaturationEntrypoint : ClientModInitializer {
    override fun onInitializeClient() {
        ColorSaturationClient.initialize()
    }
}
