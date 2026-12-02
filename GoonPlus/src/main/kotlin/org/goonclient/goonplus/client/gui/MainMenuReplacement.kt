package org.goonclient.goonplus.client.gui

import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
//? if > 1.8.9
import com.mojang.realmsclient.RealmsMainScreen
import org.goonclient.goonplus.client.MainMenuChoice
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.GoonPlusMainMenuConfig
import org.goonclient.goonplus.client.GoonPlusPauseConfig
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyPage
import org.goonclient.goonplus.client.gui.lobbyshell.onboardingPending
import org.goonclient.goonplus.client.gui.pausescreen.PauseScreenStyle
import org.goonclient.goonplus.client.lobby.LOBBY_LOGGER
import org.goonclient.goonplus.client.lobby.LobbyScene
import org.goonclient.goonplus.client.utils.ClientPlatform

object MainMenuReplacement {
    private var playing = false
    private var lobbyFailed = false
    private var vanillaServerList = false

    internal fun choice(): MainMenuChoice {
        val chosen = GoonPlusMainMenuConfig.mainMenu
        return if (chosen == MainMenuChoice.LOBBY && lobbyFailed) MainMenuChoice.VANILLA else chosen
    }

    @JvmStatic
    fun lobbyUnavailable(): Boolean = lobbyFailed

    @JvmStatic
    fun enabled(): Boolean = choice() == MainMenuChoice.LOBBY

    @JvmStatic
    fun replacesTitleScreen(): Boolean = choice() != MainMenuChoice.VANILLA

    @JvmStatic
    fun isMenu(screen: Screen?): Boolean = screen is GoonPlusLobbyScreen || screen is GoonPlusMainMenuScreen

    @JvmStatic
    fun alreadyOpen(): Boolean = ClientPlatform.currentScreen().let { isMenu(it) || it is GoonPlusOnboardingScreen }

    @JvmStatic
    fun create(): Screen = when {
        choice() != MainMenuChoice.GOONPLUS -> GoonPlusLobbyScreen()
        onboardingPending() -> GoonPlusOnboardingScreen()
        else -> GoonPlusMainMenuScreen()
    }

    @JvmStatic
    fun open() = ClientPlatform.setScreen(create())

    fun dismissVanillaOffer() {
        GoonPlusConfig.vanillaOfferDismissed = true
        GoonPlusConfig.save()
    }

    fun useVanillaOffer() {
        GoonPlusConfig.brandedStartup = false
        GoonPlusPauseConfig.pauseScreenStyle = PauseScreenStyle.VANILLA
        GoonPlusPauseConfig.save()
        dismissVanillaOffer()
        switchTo(MainMenuChoice.GOONPLUS)
    }

    @JvmStatic
    fun switchToLobby() = switchTo(MainMenuChoice.LOBBY)

    @JvmStatic
    fun switchToGoonPlusMenu() = switchTo(MainMenuChoice.GOONPLUS)

    @JvmStatic
    fun switchToVanilla() = switchTo(MainMenuChoice.VANILLA)

    private fun switchTo(choice: MainMenuChoice) {
        GoonPlusMainMenuConfig.mainMenu = choice
        GoonPlusMainMenuConfig.save()
        if (choice != MainMenuChoice.LOBBY) LobbyScene.stop()
        ClientPlatform.setScreen(if (replacesTitleScreen()) create() else TitleScreen())
    }

    fun fallBackToVanilla() {
        val (reason, cause) = runCatching { LobbyScene.failure() }.getOrElse { "unknown" to it }
        LOBBY_LOGGER.error("The lobby can't run because {}, using the vanilla title screen until the next launch", reason, cause)
        lobbyFailed = true
        LobbyScene.stop()
        ClientPlatform.setScreen(
            when {
                ClientPlatform.inWorld() -> null
                onboardingPending() -> GoonPlusOnboardingScreen()
                else -> TitleScreen()
            },
        )
    }

    fun openVanillaServerList(screen: JoinMultiplayerScreen) {
        vanillaServerList = true
        try {
            ClientPlatform.setScreen(screen)
        } finally {
            vanillaServerList = false
        }
    }

    private fun keepsVanillaServerList(): Boolean =
        vanillaServerList || ClientPlatform.currentScreen() is JoinMultiplayerScreen

    @JvmStatic
    fun replaceLists(screen: Screen?): Screen? {
        val inWorld = ClientPlatform.inWorld() && !LobbyScene.terrainActive()
        if (inWorld) playing = true
        val left = playing && !inWorld
        if (left && screen is TitleScreen) playing = false
        if (!enabled()) {
            if (inWorld || screen !is GoonPlusLobbyScreen) return screen
            playing = false
            LobbyScene.stop()
            return TitleScreen()
        }
        if (left && screen is GoonPlusLobbyScreen) {
            playing = false
            screen.showPage(LobbyPage.Home)
            return screen
        }
        if (inWorld) return screen
        //? if > 1.8.9 {
        if (left && screen is RealmsMainScreen) {
            playing = false
            return lobbyPage(LobbyPage.Home)
        }
        //?}
        when (screen?.javaClass) {
            JoinMultiplayerScreen::class.java -> {
                if (!left && keepsVanillaServerList()) return screen
                if (!left) return lobbyPage(LobbyPage.Multiplayer)
                playing = false
                return lobbyPage(LobbyPage.Home)
            }
            SelectWorldScreen::class.java -> return lobbyPage(LobbyPage.Singleplayer)
        }
        return screen
    }

    private fun lobbyPage(page: LobbyPage): Screen {
        val open = ClientPlatform.currentScreen() as? GoonPlusLobbyScreen ?: return GoonPlusLobbyScreen(page)
        open.showPage(page)
        return open
    }
}
