@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonconfig.api.ui.v1.page

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
public sealed interface GoonConfigDestination {
    @ExperimentalGoonConfigUiApi
    public data class Page(public val id: String) : GoonConfigDestination

    @ExperimentalGoonConfigUiApi
    public data class ModConfig(public val target: ModConfigTarget) : GoonConfigDestination

    @ExperimentalGoonConfigUiApi
    public data class Custom(public val page: GoonConfigPage) : GoonConfigDestination
}
