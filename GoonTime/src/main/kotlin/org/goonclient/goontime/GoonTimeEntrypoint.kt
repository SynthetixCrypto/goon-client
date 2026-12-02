package org.goonclient.goontime

import net.fabricmc.api.ClientModInitializer

import org.goonclient.goontime.client.GoonTimeClient

class GoonTimeEntrypoint : ClientModInitializer {

    override fun onInitializeClient() {
        GoonTimeClient.initialize()
    }
}
