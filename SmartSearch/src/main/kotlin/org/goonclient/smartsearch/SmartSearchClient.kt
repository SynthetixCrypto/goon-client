@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.smartsearch

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.goonclient.goonconfig.api.event.v1.EventManager
import org.goonclient.goonconfig.api.event.v1.events.ShutdownEvent
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.search.SearchProviders
import org.goonclient.smartsearch.cache.RemoteCacheProvider
import org.goonclient.smartsearch.config.SmartSearchConfig
import org.goonclient.smartsearch.index.DataStore
import org.goonclient.smartsearch.index.Embedder
import org.goonclient.smartsearch.model.ArcticEmbedXsFactory
import org.goonclient.smartsearch.model.ModelController
import org.goonclient.smartsearch.search.SmartSearchProvider
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object SmartSearchClient {
    val LOGGER: Logger = LoggerFactory.getLogger(SmartSearchClient::class.java)

    private val job = SupervisorJob()

    /**
     * Scope for all background work touching [DataStore]. Canceled on shutdown.
     */
    internal val scope = CoroutineScope(Dispatchers.Default + job)

    internal fun init() {
        SmartSearchConfig.preload()
        RemoteCacheProvider.register()
        SearchProviders.register(SmartSearchProvider)
        if (SmartSearchConfig.enableSemantic) {
            startModel()
        }
        EventManager.register(ShutdownEvent::class.java) { _ ->
            shutdown()
        }
        DataStore.removeTrackedStaleEntries()
    }

    internal fun startModel() {
        RemoteCacheProvider.sync()
        scope.launch {
            ModelController.init(ArcticEmbedXsFactory)
            Embedder.startEmbeddings()
        }
    }

    private fun shutdown() {
        runBlocking { job.cancelAndJoin() }
        DataStore.close()
    }
}