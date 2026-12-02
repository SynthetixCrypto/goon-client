package org.goonclient.goonconfig.api.ui.v1.search

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
public class SearchDocument internal constructor(public val id: String, public val scopes: Set<SearchScope>, public val metadata: SearchMetadata) {
    override fun toString(): String = "SearchDocument(id=$id, scopes=$scopes)"
}
