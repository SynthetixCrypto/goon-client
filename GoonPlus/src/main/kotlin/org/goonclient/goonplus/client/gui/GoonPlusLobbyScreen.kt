@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import androidx.compose.runtime.Composable
import com.mojang.blaze3d.platform.InputConstants
//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor
//?} elif > 1.8.9 {
/*import net.minecraft.client.gui.GuiGraphics
*///?} else {
/*import net.minecraft.client.gui.screen.Screen
*///?}
import org.goonclient.goonconfig.api.ui.v1.components.ProvidePopupSounds
import org.goonclient.goonconfig.api.ui.v1.platform.GoonConfigComposeScreen
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindManager
import org.goonclient.goonconfig.api.ui.v1.keybind.TextInputFocus
import org.goonclient.goonconfig.internal.GoonConfigConfig
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyShell
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyPage
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyRoot
import org.goonclient.goonplus.client.gui.lobbyshell.StartupAccessibility
import org.goonclient.goonplus.client.lobby.LobbyAntics
import org.goonclient.goonplus.client.lobby.LobbyScene
import org.goonclient.goonplus.client.lobby.StartupOverlay
//? if > 1.8.9 {
import java.nio.file.Path
import org.goonclient.goonplus.client.gui.screens.packs.PackDrops
//?}

class GoonPlusLobbyScreen internal constructor(firstPage: LobbyPage) : GoonConfigComposeScreen(previous = null) {
    constructor() : this(LobbyPage.Home)

    internal val lobby = LobbyShell(this, firstPage)

    override val closeOnEscape: Boolean get() = false

    override val blurBackground: Boolean get() = false

    override val dimBackground: Boolean get() = false

    override fun init() {
        lobby.open()
        super.init()
    }

    //? if > 1.8.9 {
    override fun onFilesDrop(files: List<Path>) {
        if (!PackDrops.drop(files)) super.onFilesDrop(files)
    }
    //?}

    override fun removed() {
        lobby.close()
        super.removed()
    }

    override fun tick() {
        super.tick()
        if (LobbyScene.cannotRun()) MainMenuReplacement.fallBackToVanilla() else lobby.tick()
    }

    private var keyNavigated = false

    override fun handleMouseClicked(button: Int): Boolean {
        keyNavigated = false
        return StartupOverlay.active || lobby.skipIntro()
    }

    override fun handleKeyPressed(key: Int, modifiers: Int): Boolean {
        if (key in navigationKeys) keyNavigated = true
        LobbyAntics.key(key, lobby.calm())
        if (lobby.setup && StartupAccessibility.handleKey(key, modifiers)) return true
        if (lobby.setup && OnboardingKeyCapture.capture(key)) return true
        if (lobby.skipIntro()) return true
        if (!lobby.setup && !TextInputFocus.isTyping && opensGoonConfig(key, modifiers)) {
            GoonPlusGoonConfigIntegration.openSettingsReturning()
            return true
        }
        if (key == InputConstants.KEY_ESCAPE) {
            if (lobby.escape()) return true
            //? if = 1.8.9 {
            /*return true
            *///?}
        }
        val enter = key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER
        if (enter && (lobby.tour != null || !keyNavigated || !LobbyA11y.keyboardFocused()) && lobby.openSocial()) return true
        return super.handleKeyPressed(key, modifiers)
    }

    //? if >= 26.1 {
    override fun extractRenderState(ctx: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, tickDelta: Float) {
        LobbyScene.start()
        if (!LobbyScene.showing()) ctx.fill(0, 0, width, height, 0xFF11171C.toInt())
        lobby.feed.pull()
        super.extractRenderState(ctx, mouseX, mouseY, tickDelta)
        lobby.feed.push()
        StartupAccessibility.frame()
        LobbyA11y.frame()
        StartupOverlay.screenFrame(client, ctx)
    }

    override fun extractBackground(ctx: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, tickDelta: Float) {
    }
    //?} elif = 1.8.9 {
    /*override fun render(mouseX: Int, mouseY: Int, tickDelta: Float) {
        LobbyScene.start()
        if (!LobbyScene.showing()) fill(0, 0, width, height, 0xFF11171C.toInt())
        lobby.feed.pull()
        super.render(mouseX, mouseY, tickDelta)
        lobby.feed.push()
        StartupAccessibility.frame()
        LobbyA11y.frame()
        StartupOverlay.legacyFrame()
    }
    *///?} else {
    /*override fun render(ctx: GuiGraphics, mouseX: Int, mouseY: Int, tickDelta: Float) {
        LobbyScene.start()
        if (!LobbyScene.showing()) ctx.fill(0, 0, width, height, 0xFF11171C.toInt())
        lobby.feed.pull()
        super.render(ctx, mouseX, mouseY, tickDelta)
        lobby.feed.push()
        StartupAccessibility.frame()
        LobbyA11y.frame()
        StartupOverlay.screenFrame(client, ctx)
    }

    override fun renderBackground(ctx: GuiGraphics, mouseX: Int, mouseY: Int, tickDelta: Float) {
    }
    *///?}

    @Composable
    override fun Content() {
        ProvidePopupSounds(false) { LobbyRoot(lobby, this) }
    }

    internal fun showPage(page: LobbyPage) = lobby.show(page)

    private fun opensGoonConfig(key: Int, modifiers: Int): Boolean {
        val bind = GoonConfigConfig.goonConfigKeybind
        if (bind.keyCodes?.contains(key) != true || bind.mouseBtns?.isNotEmpty() == true) return false
        return bind.test(KeybindManager.heldKeys + key, emptySet(), (modifiers and MODIFIER_MASK).toByte())
    }

    private companion object {
        const val MODIFIER_MASK = 0xF
        val navigationKeys = intArrayOf(
            InputConstants.KEY_TAB, InputConstants.KEY_UP, InputConstants.KEY_DOWN, InputConstants.KEY_LEFT, InputConstants.KEY_RIGHT,
        )
    }
}
