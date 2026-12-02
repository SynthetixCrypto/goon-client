@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonconfig.api.ui.v1

import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.ui.v1.internal.loadBridge
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindManager
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigDestination
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigPage

/**
 * Utility for opening the GoonConfig UI
 *
 * A route is any destination registered in the GoonConfig navigation graph such as a page a mod added itself
 *
 * Opening on a route that is not registered logs an error and falls back to the mods page
 *
 * Kotlin
 * ```
 * GoonConfigUI.open()
 * GoonConfigUI.open(MyModRoute)
 * ```
 *
 * Java
 * ```
 * GoonConfigUI.open();
 * GoonConfigUI.open(MyModRoute.INSTANCE);
 * ```
 */
public object GoonConfigUI {
    private val LOGGER = LogManager.getLogger("Goon Config/UI")

    /**
     * Bridge into the GoonConfig UI screen if present
     */
    private val bridge: GoonConfigUIBridge? by lazy {
        loadBridge(GoonConfigUIBridge::class.java, "the Goon Config UI cannot be opened")
    }

    @JvmStatic
    public fun open() {
        show(null)
    }

    @ExperimentalGoonConfigUiApi
    @JvmStatic
    public fun open(destination: GoonConfigDestination? = null) {
        show(routeOf(destination))
    }

    @ExperimentalGoonConfigUiApi
    @JvmStatic
    @JvmOverloads
    public fun open(page: GoonConfigPage, argument: Any? = null) {
        if (argument == null) {
            open(GoonConfigDestination.Custom(page))
            return
        }
        val bridge = bridge
        if (bridge == null) {
            LOGGER.warn("Cannot open the Goon Config UI: no GoonConfigUIBridge is available")
            return
        }
        bridge.openPage(page, argument)
    }

    @ExperimentalGoonConfigUiApi
    @JvmStatic
    public val currentPageArgument: Any?
        get() = bridge?.takePageArgument()

    @ExperimentalGoonConfigUiApi
    @JvmStatic
    public fun open(pageId: String) {
        open(GoonConfigDestination.Page(pageId))
    }

    /**
     * Opens the GoonConfig UI on [route] or on the page set by the user's opening behavior when null
     *
     * [route] must be a destination registered in the GoonConfig navigation graph
     *
     * An unregistered route falls back to the mods page
     *
     * If the UI is already open it navigates to [route] in place
     */
    @Deprecated("Open a GoonConfigDestination, a GoonConfigPage or a page id instead")
    @JvmStatic
    public fun open(route: Any? = null) {
        show(normalizeRoute(route))
    }

    private fun show(route: Any?) {
        val bridge = bridge
        if (bridge == null) {
            LOGGER.warn("Cannot open the Goon Config UI: no GoonConfigUIBridge is available")
            return
        }
        bridge.open(route)
    }

    private fun routeOf(destination: GoonConfigDestination?): Any? = when (destination) {
        null -> null
        is GoonConfigDestination.Page -> destination.id
        is GoonConfigDestination.ModConfig -> destination.target
        is GoonConfigDestination.Custom -> destination.page
    }

    private fun normalizeRoute(route: Any?): Any? = when (route) {
        is GoonConfigDestination -> routeOf(route)
        else -> route
    }

    /**
     * Builds the GoonConfig UI screen opened on [route] without showing it for callers that set the screen
     * themselves
     *
     * Returns null when the GoonConfig UI is unavailable
     *
     * [route] must be a destination registered in the GoonConfig navigation graph
     *
     * An unregistered route falls back to the mods page
     *
     * When null the screen opens on the page set by the user's opening behavior
     */
    @JvmStatic
    @JvmOverloads
    public fun createScreen(route: Any? = null): Any? = bridge?.createScreen(normalizeRoute(route))

    @ExperimentalGoonConfigUiApi
    @JvmStatic
    public fun isGoonConfigScreen(screen: Any?): Boolean = bridge?.isGoonConfigScreen(screen) ?: false

    @ExperimentalGoonConfigUiApi
    @JvmStatic
    public fun ensureInitialized() {
        try {
            Class.forName(KeybindManager::class.java.name, true, KeybindManager::class.java.classLoader)
        } catch (t: Throwable) {
            LOGGER.warn("Failed to arm the Goon Config keybind handlers", t)
        }
        bridge?.ensureInitialized()
    }
}
