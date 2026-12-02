@file:OptIn(ExperimentalGoonConfigUiApi::class)

package dev.goonclient.menu.gui

import net.minecraft.client.gui.screens.Screen
import dev.goonclient.menu.GoonMenuConfig
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.platform.GoonConfigScreens

object MainMenuReplacement {
    @JvmStatic
    fun enabled(): Boolean = !GoonMenuConfig.useVanillaMainMenu

    @JvmStatic
    fun alreadyOpen(): Boolean = currentScreen() is GoonMenuScreen

    @JvmStatic
    fun create(): Screen = GoonMenuScreen()

    @JvmStatic
    fun open(): Boolean {
        openScreen(create())
        return alreadyOpen()
    }

    @JvmStatic
    fun currentScreen(): Screen? = GoonConfigScreens.current()

    fun openScreen(screen: Screen) = GoonConfigScreens.display(screen)
}
