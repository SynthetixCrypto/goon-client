package org.goonclient.goonconfig.api.ui.v1.page

import androidx.compose.runtime.Composable
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.internal.componentsBridge

@Deprecated("Returns an empty query outside a Goon Config page. Use currentPageSearchQueryOrNull.", ReplaceWith("currentPageSearchQueryOrNull"))
@ExperimentalGoonConfigUiApi
public val currentPageSearchQuery: String
    @Composable get() = componentsBridge().pageSearchQuery()

@ExperimentalGoonConfigUiApi
public val currentPageSearchQueryOrNull: String?
    @Composable get() = componentsBridge().pageSearchQueryOrNull()
