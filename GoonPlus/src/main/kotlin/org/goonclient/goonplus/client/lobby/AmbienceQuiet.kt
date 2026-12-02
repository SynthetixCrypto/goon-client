package org.goonclient.goonplus.client.lobby

import net.minecraft.client.Minecraft
import org.goonclient.goonconfig.internal.ui.sound.UiSounds
import org.goonclient.goonplus.client.GoonPlusLobbyConfig
import org.goonclient.goonplus.client.gui.pausescreen.PauseEvergreenMedia
import org.goonclient.goonplus.client.utils.ClientPlatform
import org.goonclient.goonplus.compat.Mods

object AmbienceQuiet {
    private const val CHECK_TICKS = 10

    private var ticks = 0
    private var watching = false

    @JvmStatic
    var quiet = false
        private set

    fun tick() {
        if (++ticks < CHECK_TICKS) return
        ticks = 0
        val watch = GoonPlusLobbyConfig.muteAmbienceDuringMedia && Mods.evergreenHud && PauseEvergreenMedia.supported() && menusOpen()
        if (watch != watching) {
            watching = watch
            if (watch) PauseEvergreenMedia.acquire() else PauseEvergreenMedia.release()
        }
        val now = GoonPlusLobbyConfig.lobbyMusicMuted || watching && PauseEvergreenMedia.playing()
        if (now == quiet) return
        quiet = now
        runCatching { (UiSounds as Any as UiAmbienceAccess).`goonplus$setQuiet`(now) }
    }

    private fun menusOpen(): Boolean = Minecraft.getInstance().level == null || ClientPlatform.currentScreen() != null
}
