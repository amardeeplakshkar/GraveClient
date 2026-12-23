package io.github.amardeeplakshkar.graveclient.client.social

import org.apache.logging.log4j.LogManager
import io.github.amardeeplakshkar.graveclient.client.PolyPlusClient
import io.github.amardeeplakshkar.graveclient.client.network.http.SpecialChatApi
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.SpecialChatStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object SpecialChatRepository {
    private val LOGGER = LogManager.getLogger()

    private val _status = MutableStateFlow<SpecialChatStatus?>(null)
    val status = _status.asStateFlow()

    fun refreshTargets() = PolyPlusClient.SCOPE.launch {
        SpecialChatApi.status()
            .onSuccess { result ->
                _status.value = result
                GroupsRepository.syncGroups()
            }
            .onFailure { LOGGER.error("Failed to refresh Special Chat status", it) }
    }
}
