package org.goonclient.behindyou

import net.fabricmc.api.ClientModInitializer
import org.goonclient.behindyou.client.BehindYouClient

class BehindYouEntrypoint : ClientModInitializer {
    override
    fun onInitializeClient() {
        BehindYouClient.initialize()
    }
}
