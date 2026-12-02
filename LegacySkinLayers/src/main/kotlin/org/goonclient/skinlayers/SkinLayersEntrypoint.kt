package org.goonclient.skinlayers

import net.ornithemc.osl.config.api.ConfigManager
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer
import org.goonclient.skinlayers.config.LegacySerializers
import org.goonclient.skinlayers.config.SkinLayersConfig

class SkinLayersEntrypoint : ClientModInitializer {
    override fun initClient() {
        LegacySerializers.register()
        ConfigManager.register(SkinLayersConfig)
    }
}
