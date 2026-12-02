package org.goonclient.goonblur

import net.fabricmc.api.ClientModInitializer
import org.goonclient.goonblur.client.GoonBlurClient

class GoonBlurEntrypoint : ClientModInitializer {
    override fun onInitializeClient() {
        GoonBlurClient.initialize()
    }
}
