package org.goonclient.goonconfig.api.ui.v1.internal

import java.util.concurrent.atomic.AtomicBoolean
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.platform.v1.Platform
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.GoonConfigUIBridge
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigPage
import org.goonclient.goonconfig.internal.GoonConfig
import org.goonclient.compose.minecraft.screen.ComposeScreen
import org.goonclient.goonconfig.internal.ui.compose.impls.GoonConfigUIScreen
import org.goonclient.goonconfig.internal.ui.navigation.PageArguments
import org.goonclient.goonconfig.internal.ui.navigation.PageRoute
import org.goonclient.goonconfig.internal.ui.navigation.graph.HomeGraph
import org.goonclient.goonconfig.internal.ui.navigation.resolveOpenTarget
import org.goonclient.goonconfig.internal.ui.shell.ShellController

private val LOGGER = LogManager.getLogger("Goon Config/UI")

class GoonConfigUIBridgeImpl : GoonConfigUIBridge {
    override fun createScreen(route: Any?): Any {
        val target = resolveOpenTarget(route)
        clearArgument(target)
        return GoonConfigUIScreen.forRoute(target)
    }

    override fun open(route: Any?) {
        val target = resolveOpenTarget(route)
        clearArgument(target)
        show(target)
    }

    private fun clearArgument(target: Any?) {
        if (target is PageRoute) PageArguments.clear(target.pageId)
    }

    private fun show(target: Any?) {
        if (target == null) {
            GoonConfigUIScreen.openLastSession()
            return
        }
        // isReady stays true after the menu closes so the screen check is what tells open from closed
        val navigation = ShellController.shared.navigation
        if (navigation.isReady && Platform.screen().current<Any?>() is GoonConfigUIScreen) {
            try {
                navigation.navigate(target)
            } catch (t: Throwable) {
                LOGGER.error("Cannot open {} in the Goon Config UI, opening the home page instead", target, t)
                navigation.navigate(HomeGraph)
            }
        } else {
            Platform.screen().display(GoonConfigUIScreen.forRoute(target))
        }
    }

    @OptIn(ExperimentalGoonConfigUiApi::class)
    override fun openPage(page: GoonConfigPage, argument: Any?) {
        val target = resolveOpenTarget(page)
        if (argument != null && target == PageRoute(page.id)) {
            PageArguments.offer(page.id, argument)
        } else {
            clearArgument(target)
        }
        show(target)
    }

    @OptIn(ExperimentalGoonConfigUiApi::class)
    override fun takePageArgument(): Any? = PageArguments.take()

    override fun isGoonConfigScreen(screen: Any?): Boolean = screen is GoonConfigUIScreen

    private val startupChecked = AtomicBoolean(false)

    @OptIn(ExperimentalGoonConfigUiApi::class)
    @Suppress("SENSELESS_COMPARISON")
    override fun ensureInitialized() {
        if (Minecraft.getInstance() == null || !startupChecked.compareAndSet(false, true)) return
        try {
            Class.forName(ComposeScreen::class.java.name, true, ComposeScreen::class.java.classLoader)
        } catch (t: Throwable) {
            LOGGER.warn("Failed to arm the Goon Config screen input handlers", t)
        }
        Minecraft.getInstance().schedule(Runnable { finishSkippedStartup() })
    }

    private fun finishSkippedStartup() {
        if (GoonConfig.isInitialized()) return
        LOGGER.warn("Goon Config did not start with the game; starting it now so its screens work")
        try {
            GoonConfig.INSTANCE.onInitializeClient()
        } catch (t: Throwable) {
            LOGGER.error("Goon Config failed to start late", t)
        }
    }
}
