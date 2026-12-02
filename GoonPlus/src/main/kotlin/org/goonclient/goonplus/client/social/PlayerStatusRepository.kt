package org.goonclient.goonplus.client.social

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.apache.logging.log4j.LogManager
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.network.http.AccountApi
import org.goonclient.goonplus.client.network.http.responses.PlayerStatus

object PlayerStatusRepository {
    private val LOGGER = LogManager.getLogger()

    private val lock = Mutex()

    private val _status = MutableStateFlow(PlayerStatus.Online)
    val status = _status.asStateFlow()

    fun refresh() = GoonPlusClient.SCOPE.launch {
        lock.withLock { load() }
    }

    @Volatile private var requested: PlayerStatus? = null

    fun set(status: PlayerStatus) {
        if (status == _status.value) return
        _status.value = status
        requested = status
        GoonPlusClient.SCOPE.launch {
            lock.withLock {
                val target = requested ?: return@withLock
                requested = null
                AccountApi.setStatus(target)
                    .onSuccess { if (requested == null) _status.value = target }
                    .onFailure {
                        LOGGER.error("Failed to set status to $target", it)
                        SocialErrors.emit("Couldn't change your status", it)
                        load()
                    }
            }
        }
    }

    private suspend fun load() {
        AccountApi.status()
            .onSuccess { if (it != PlayerStatus.Unknown && requested == null) _status.value = it }
            .onFailure { LOGGER.warn("Failed to load account status", it) }
    }
}
