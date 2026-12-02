package dev.goonclient.menu

import net.fabricmc.api.ClientModInitializer

class GoonMenuEntrypoint : ClientModInitializer {
    override fun onInitializeClient() {
        GoonMenuConfig.preload()
    }
}
