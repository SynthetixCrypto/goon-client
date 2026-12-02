package org.goonclient.goonconfig.api.ui.v1.internal

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.InternalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.search.SearchDocument
import org.goonclient.goonconfig.api.ui.v1.search.SearchMetadata
import org.goonclient.goonconfig.api.ui.v1.search.SearchProvider
import org.goonclient.goonconfig.api.ui.v1.search.SearchScope

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
public interface GoonConfigUISearchBridge {
    public fun register(provider: SearchProvider)

    public fun unregister(provider: SearchProvider): Boolean

    public fun documentIds(): Set<String>

    public fun document(id: String): SearchDocument?
}

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
public object SearchInterop {
    @JvmStatic
    public fun scope(key: String): SearchScope = SearchScope(key)

    @JvmStatic
    public fun metadata(
        title: String?,
        id: String?,
        description: String?,
        section: String?,
        category: String?,
        subcategory: String?,
        tags: List<String>,
        modTitle: String?,
        modDescription: String?,
        path: String?,
    ): SearchMetadata = SearchMetadata(title, id, description, section, category, subcategory, tags, modTitle, modDescription, path)

    @JvmStatic
    public fun document(id: String, scopes: Set<SearchScope>, metadata: SearchMetadata): SearchDocument = SearchDocument(id, scopes, metadata)
}

@ExperimentalGoonConfigUiApi
private val loadedSearchBridge: GoonConfigUISearchBridge? by lazy {
    loadBridge(GoonConfigUISearchBridge::class.java, "Goon Config search providers cannot be registered")
}

@ExperimentalGoonConfigUiApi
internal fun searchBridge(): GoonConfigUISearchBridge? = loadedSearchBridge

@ExperimentalGoonConfigUiApi
internal fun requireSearchBridge(): GoonConfigUISearchBridge =
    loadedSearchBridge ?: error("No GoonConfigUISearchBridge is available; Goon Config search providers cannot be registered")
