package org.goonclient.waveycapes

import net.ornithemc.osl.config.api.ConfigManager
import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer
import org.goonclient.waveycapes.config.LegacySerializers
import org.goonclient.waveycapes.config.WaveyCapesConfig

class WaveyCapesEntrypoint : ClientModInitializer {
    override fun initClient() {
        LegacySerializers.register()
        ConfigManager.register(WaveyCapesConfig)
    }
}
