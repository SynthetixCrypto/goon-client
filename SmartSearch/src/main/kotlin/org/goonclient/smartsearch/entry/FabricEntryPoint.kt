package org.goonclient.smartsearch.entry

import net.fabricmc.api.ClientModInitializer
import org.goonclient.smartsearch.SmartSearchClient

class FabricEntryPoint : ClientModInitializer {
    override fun onInitializeClient() {
        SmartSearchClient.init()
    }
}