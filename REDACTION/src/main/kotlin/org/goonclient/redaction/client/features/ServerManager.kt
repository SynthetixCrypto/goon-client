package org.goonclient.redaction.client.features

import org.goonclient.goonconfig.api.event.v1.eventHandler
import org.goonclient.goonconfig.api.event.v1.events.ServerJoinEvent
import org.goonclient.goonconfig.utils.v1.dsl.mc
import org.goonclient.redaction.client.RedactionConfig

object ServerManager {
    fun initialize() {
        eventHandler<ServerJoinEvent> { _ ->
            saveLastServerIp()
        }
    }

    @JvmStatic
    fun showsButton() = RedactionConfig.modEnabled && RedactionConfig.lastServerJoined && RedactionConfig.lastServerIP.isNotBlank()

    private fun saveLastServerIp() {
        if (!RedactionConfig.lastServerJoined) return
        //? if >1.8.9 {
        if (mc.singleplayerServer == null || mc.singleplayerServer!!.isPublished) {
            val server = mc.currentServer?.takeUnless { it.isRealm || it.isLan } ?: return
            RedactionConfig.lastServerIP = server.ip
            RedactionConfig.save()
        }
        //?} else {
        /*if (!mc.isSingleplayer) {
            val server = mc.currentServerEntry?.takeUnless { it.isLocal } ?: return
            RedactionConfig.lastServerIP = server.ip
            RedactionConfig.save()
        }
        *///?}
    }
}
