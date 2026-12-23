package io.github.amardeeplakshkar.graveclient.client.network.http

import io.github.amardeeplakshkar.graveclient.client.PolyPlusClient
import io.github.amardeeplakshkar.graveclient.client.PolyPlusConfig
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.SpecialChatStatus
import io.github.amardeeplakshkar.graveclient.client.social.ChatIdentity.applyActAs

object SpecialChatApi {
    suspend fun status(): Result<SpecialChatStatus> =
        PolyPlusClient.HTTP.getBodyAuthorized("${PolyPlusConfig.apiUrl}/special-chat") { applyActAs() }
}
