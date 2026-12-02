package org.goonclient.goonconfig.api.ui.v1

import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigPage

/**
 * Platform bridge that builds and shows the GoonConfig UI screen
 */
public interface GoonConfigUIBridge {
    /** Creates the GoonConfig UI screen opened on [route] or on the configured opening page when null */
    public fun createScreen(route: Any?): Any

    /** Shows the GoonConfig UI on [route] navigating in place when it is already open */
    public fun open(route: Any?)

    public fun isGoonConfigScreen(screen: Any?): Boolean = false

    @ExperimentalGoonConfigUiApi
    public fun openPage(page: GoonConfigPage, argument: Any?) {
        open(page)
    }

    @ExperimentalGoonConfigUiApi
    public fun takePageArgument(): Any? = null

    @ExperimentalGoonConfigUiApi
    public fun ensureInitialized() {}
}
