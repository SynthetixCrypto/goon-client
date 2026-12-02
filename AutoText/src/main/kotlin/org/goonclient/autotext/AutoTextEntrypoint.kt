package org.goonclient.autotext

import net.fabricmc.api.ClientModInitializer
import org.goonclient.autotext.client.AutoTextClient

class AutoTextEntrypoint : ClientModInitializer {
    override fun onInitializeClient() = AutoTextClient.initialize()
}
