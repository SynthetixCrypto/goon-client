@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.smartsearch.search

import kotlinx.coroutines.runBlocking
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.search.SearchDocument
import org.goonclient.goonconfig.api.ui.v1.search.SearchProvider
import org.goonclient.goonconfig.api.ui.v1.search.SearchScope
import org.goonclient.smartsearch.SmartSearchClient
import org.goonclient.smartsearch.config.SmartSearchConfig
import org.goonclient.smartsearch.index.DataStore
import org.goonclient.smartsearch.index.Embedder
import org.goonclient.smartsearch.index.SearchIndex
import org.goonclient.smartsearch.model.ModelController

object SmartSearchProvider : SearchProvider() {
    override val priority: Int = 1

    override fun isAvailable(): Boolean {
        return DataStore.status == SearchIndex.Status.READY && SmartSearchConfig.enabled
    }

    override fun search(
        query: String,
        scopes: Set<SearchScope>
    ): List<String> {
        val params = SmartSearchConfig.params
        if (SearchScope.MODS !in scopes || scopes.size == 1) {
            return SearchEngine.rank(DataStore, query, scopes, params, ::embed)
        }
        val mods = SearchEngine.rank(DataStore, query, setOf(SearchScope.MODS), params, ::embed)
        val rest = SearchEngine.rank(DataStore, query, scopes - SearchScope.MODS, params, ::embed)
        return (mods + rest).distinct()
    }

    override fun onCorpusUpdate(
        added: List<SearchDocument>,
        removed: Set<String>
    ) {
        Embedder.dropQueued(removed)
        Embedder.queueEmbedding(runBlocking { DataStore.ingest(added) })
        DataStore.updateTrackedStaleEntries()
    }

    /** The query as a vector, or null if the model isn't available */
    private fun embed(query: String): FloatArray? {
        if (!ModelController.isReady() || !SmartSearchConfig.enableSemantic) return null
        return runCatching {
            ModelController.getModel().embed(
                ModelController.getQueryPrefix() + query
            ).content().vector()
        }.onFailure { e ->
            SmartSearchClient.LOGGER.error("Error while searching $query", e)
        }.getOrNull()
    }
}
