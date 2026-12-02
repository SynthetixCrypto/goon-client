package org.goonclient.goonplus.client.gui.screens

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.Screen
//?} else {
/*import net.minecraft.client.gui.screen.Screen
*///?}
import org.goonclient.goonplus.client.GoonPlusScreensConfig
import org.goonclient.goonplus.client.MainMenuChoice
import org.goonclient.goonplus.client.gui.MainMenuReplacement
import org.goonclient.goonplus.client.gui.GoonPlusLobbyScreen
import org.goonclient.goonplus.client.gui.GoonPlusMainMenuScreen
import org.goonclient.goonplus.client.gui.pausescreen.GoonClientPauseScreen
import org.goonclient.goonplus.client.gui.screens.connection.ConnectionRoutes
import org.goonclient.goonplus.client.gui.screens.packs.PackRoutes
import org.goonclient.goonplus.client.gui.screens.realms.RealmsRoutes
import org.goonclient.goonplus.client.gui.screens.settings.SettingsRoutes
import org.goonclient.goonplus.client.gui.screens.world.WorldRoutes
import org.goonclient.goonplus.client.gui.screens.worldoptions.WorldOptionsRoutes
import org.goonclient.goonplus.client.lobby.LobbyScene
import org.goonclient.goonplus.client.utils.ClientPlatform

enum class ScreenShell { Lobby, Menu, InGame }

class Routed(val screen: Screen?, val consumed: Boolean) {
    companion object {
        fun show(screen: Screen?) = Routed(screen, false)
        val Consumed = Routed(null, true)
    }
}

object ScreenRouter {
    @JvmStatic
    fun route(screen: Screen?): Routed {
        if (screen == null) WorldRoutes.forget()
        if (screen == null || screen is ShellScreen) return Routed.show(screen)
        WorldRoutes.wrapperOf(screen)?.let { return it }
        RealmsRoutes.wrapperOf(screen)?.let { return it }
        val current = ClientPlatform.currentScreen()
        val origin = originOf(current)
        val inLobby = origin == ScreenShell.Lobby
        val config = GoonPlusScreensConfig
        return (if (config.customSettings) SettingsRoutes.route(screen, origin) else null)
            ?: (if (config.customWorlds || inLobby) WorldRoutes.route(screen, origin) else null)
            ?: (if (config.customConnecting) ConnectionRoutes.route(screen, origin) else null)
            ?: (if (config.customSettings) PackRoutes.route(screen, origin) else null)
            ?: (if (config.customSettings) WorldOptionsRoutes.route(screen, origin) else null)
            ?: (if (config.customRealms) RealmsRoutes.route(screen, origin) else null)
            ?: Routed.show(screen)
    }

    fun originOf(current: Screen?): ScreenShell? = when (current) {
        is GoonPlusLobbyScreen -> ScreenShell.Lobby
        is GoonPlusMainMenuScreen -> ScreenShell.Menu
        is GoonClientPauseScreen -> ScreenShell.InGame
        is ShellScreen -> current.shell
        else -> null
    }

    fun contextShell(): ScreenShell =
        if (!inGame() && MainMenuReplacement.choice() == MainMenuChoice.LOBBY) ScreenShell.Lobby else fallbackShell()

    fun fallbackShell(): ScreenShell = if (inGame()) ScreenShell.InGame else ScreenShell.Menu

    private fun inGame(): Boolean = ClientPlatform.inWorld() && !LobbyScene.terrainActive()

    fun lobby(): GoonPlusLobbyScreen? = ClientPlatform.currentScreen() as? GoonPlusLobbyScreen
}
