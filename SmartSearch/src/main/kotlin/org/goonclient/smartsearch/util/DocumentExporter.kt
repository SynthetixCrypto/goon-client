@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.smartsearch.util

import com.google.gson.GsonBuilder
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.search.SearchMetadata
import org.goonclient.goonconfig.api.ui.v1.search.SearchProviders
import org.goonclient.smartsearch.SmartSearchClient
import org.goonclient.smartsearch.index.toKey
import kotlin.io.path.Path
import kotlin.io.path.bufferedWriter

private class ExportedDocument(
    val id: String,
    val scopes: List<String>,
    val metadata: SearchMetadata,
)

object DocumentExporter {
    private val EXPORT_PATH = Path("smartsearch-documents.json")
    private val GSON = GsonBuilder().setPrettyPrinting().create()

    fun export() {
        // Strip out payload
        val documents = SearchProviders.documentIds().mapNotNull(SearchProviders::document).map { doc ->
            ExportedDocument(doc.id, doc.scopes.map { it.toKey() }, doc.metadata)
        }
        runCatching {
            EXPORT_PATH.bufferedWriter().use { GSON.toJson(documents, it) }
        }.onSuccess {
            SmartSearchClient.LOGGER.info("Exported ${documents.size} search documents to ${EXPORT_PATH.toAbsolutePath()}")
        }.onFailure {
            SmartSearchClient.LOGGER.error("Failed to export search documents", it)
        }
    }
}