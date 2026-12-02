package org.goonclient.redaction.client

import net.fabricmc.api.ClientModInitializer
import org.goonclient.goonconfig.utils.v1.dsl.addDefaultCommand
import org.goonclient.redaction.client.features.particles.ParticleManager
import org.goonclient.redaction.client.features.ServerManager

object RedactionClient : ClientModInitializer {
    override fun onInitializeClient() {
        RedactionConfig.preload()
        RedactionConfig.addDefaultCommand()

        ServerManager.initialize()
        ParticleManager.initialize()
    }
}
