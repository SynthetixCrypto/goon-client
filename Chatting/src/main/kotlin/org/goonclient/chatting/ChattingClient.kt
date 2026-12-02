package org.goonclient.chatting

import net.fabricmc.api.ClientModInitializer
import org.goonclient.chatting.chat.ChatShortcuts
import org.goonclient.chatting.chat.ChatTabs
import org.goonclient.chatting.chat.HeadTextures
import org.goonclient.chatting.compat.ChatHeadsCompat
import org.goonclient.chatting.compat.ChatImpressiveAnimationCompat
import org.goonclient.chatting.compat.TextTunnelsCompat
import org.goonclient.chatting.config.ChattingConfig
import org.goonclient.chatting.hud.ChatWindowHud
import org.goonclient.goonconfig.api.event.v1.EventManager
import org.goonclient.goonconfig.api.event.v1.events.ResourceFinishedLoading
import org.goonclient.goonconfig.api.event.v1.events.ServerJoinEvent
import org.goonclient.goonconfig.api.event.v1.events.TickEvent
import org.goonclient.goonconfig.api.hud.v1.HudManager

object ChattingClient : ClientModInitializer {

    override fun onInitializeClient() {
        ChattingConfig.preload()

        ChatShortcuts.initialize()
        ChatTabs.initialize()

        HudManager.register(ChatWindowHud())

        EventManager.register(ServerJoinEvent::class.java, Runnable { TextTunnelsCompat.reevaluate() })
        EventManager.register(ServerJoinEvent::class.java, Runnable { ChatHeadsCompat.reevaluate() })
        EventManager.register(ServerJoinEvent::class.java, Runnable { ChatImpressiveAnimationCompat.reevaluate() })
        EventManager.register(TickEvent.End::class.java, Runnable { HeadTextures.tick() })
        // default skins are reloaded in place
        EventManager.register(ResourceFinishedLoading::class.java, Runnable { HeadTextures.invalidate() })
    }
}
