package org.goonclient.goonplus.client.social

import org.apache.logging.log4j.LogManager
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.network.http.SpecialChatApi
import org.goonclient.goonplus.client.network.http.responses.SpecialChatStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object SpecialChatRepository {
    private val LOGGER = LogManager.getLogger()

    private val _status = MutableStateFlow<SpecialChatStatus?>(null)
    val status = _status.asStateFlow()

    fun refreshTargets() = GoonPlusClient.SCOPE.launch {
        SpecialChatApi.status()
            .onSuccess { result ->
                _status.value = result
                GroupsRepository.syncGroups()
            }
            .onFailure { LOGGER.error("Failed to refresh Special Chat status", it) }
    }
}
