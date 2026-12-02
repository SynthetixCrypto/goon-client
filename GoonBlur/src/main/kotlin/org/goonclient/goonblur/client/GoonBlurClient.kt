package org.goonclient.goonblur.client

import org.goonclient.goonconfig.api.commands.v1.CommandManager
import org.goonclient.goonconfig.utils.v1.dsl.addDefaultCommand
import org.goonclient.goonblur.GoonBlurConstants

object GoonBlurClient {
    fun initialize() {
        GoonBlurConfig.preload()
        CommandManager.register(GoonBlurConfig.addDefaultCommand(GoonBlurConstants.ID))
    }
}
