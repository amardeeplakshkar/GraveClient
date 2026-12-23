package io.github.amardeeplakshkar.graveclient.client.network.http

import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.setBody
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.statement.bodyAsText
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.ContentType
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.HttpMethod
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.contentType
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.isSuccess
import io.github.amardeeplakshkar.graveclient.client.PolyPlusClient
import io.github.amardeeplakshkar.graveclient.client.PolyPlusConfig
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.SharedEmotePrivacy
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.SharedEmotePrivacyBody
import io.github.amardeeplakshkar.graveclient.client.utils.runSuspendCatching

object SharedEmoteApi {
    suspend fun privacy(): Result<SharedEmotePrivacy> =
        PolyPlusClient.HTTP.getBodyAuthorized<SharedEmotePrivacyBody>("${PolyPlusConfig.apiUrl}/account/shared-emote-privacy").map { it.privacy }

    suspend fun setPrivacy(privacy: SharedEmotePrivacy): Result<Unit> = runSuspendCatching {
        require(privacy != SharedEmotePrivacy.Unknown) { "Pick everyone, friends or nobody" }
        val response = PolyPlusClient.HTTP.requestAuthorized("${PolyPlusConfig.apiUrl}/account/shared-emote-privacy", HttpMethod.Put) {
            contentType(ContentType.Application.Json)
            setBody(SharedEmotePrivacyBody(privacy))
        }
        check(response.status.isSuccess()) { "HTTP ${response.status.value}: ${response.bodyAsText()}" }
    }
}
