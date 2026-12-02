package org.goonclient.goonnametag

import net.fabricmc.api.ClientModInitializer
import org.goonclient.goonnametag.client.GoonNametagClient

class GoonNametagEntrypoint : ClientModInitializer {
    override
    fun onInitializeClient() {
        GoonNametagClient.initialize()
    }
}
