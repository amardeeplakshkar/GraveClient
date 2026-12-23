package io.github.amardeeplakshkar.graveclient.client.network.http

import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.ClientRequestException
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.ServerResponseException
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.setBody
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.statement.bodyAsText
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.ContentType
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.HttpMethod
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.HttpStatusCode
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.contentType
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.isSuccess
import io.github.amardeeplakshkar.graveclient.client.PolyPlusClient
import io.github.amardeeplakshkar.graveclient.client.PolyPlusConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.LinkedAccountInfo
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.PlayerStatus
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.PlayerStatusBody
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.StartLinkResponse
import io.github.amardeeplakshkar.graveclient.client.utils.runSuspendCatching

@Serializable
private data class LinkPuidRequest(@SerialName("product_user_id") val productUserId: String)

object AccountApi {
    suspend fun linkPuid(productUserId: String): Result<Unit> = runSuspendCatching {
        PolyPlusClient.HTTP.postAuthorized("${PolyPlusConfig.apiUrl}/account/link-puid") {
            contentType(ContentType.Application.Json)
            setBody(LinkPuidRequest(productUserId))
        }
        Unit
    }

    suspend fun status(): Result<PlayerStatus> =
        PolyPlusClient.HTTP.getBodyAuthorized<PlayerStatusBody>("${PolyPlusConfig.apiUrl}/account/status").map { it.status }

    suspend fun setStatus(status: PlayerStatus): Result<Unit> = runSuspendCatching {
        val response = PolyPlusClient.HTTP.requestAuthorized("${PolyPlusConfig.apiUrl}/account/status", HttpMethod.Put) {
            contentType(ContentType.Application.Json)
            setBody(PlayerStatusBody(status))
        }
        check(response.status.isSuccess()) { "HTTP ${response.status.value}: ${response.bodyAsText()}" }
    }

    suspend fun links(): Result<List<LinkedAccountInfo>> =
        PolyPlusClient.HTTP.getBodyAuthorized<List<LinkedAccountInfo>>("${PolyPlusConfig.apiUrl}/account/links")

    suspend fun startDiscordLink(): Result<String> =
        PolyPlusClient.HTTP.postBodyAuthorized<StartLinkResponse>("${PolyPlusConfig.apiUrl}/account/links/discord").map { it.url }

    suspend fun unlink(provider: String): Result<Unit> = runSuspendCatching {
        val response = PolyPlusClient.HTTP.deleteAuthorized("${PolyPlusConfig.apiUrl}/account/links/$provider")
        if (!response.status.isSuccess() && response.status != HttpStatusCode.NotFound) {
            val text = response.bodyAsText()
            throw if (response.status.value >= 500) ServerResponseException(response, text) else ClientRequestException(response, text)
        }
    }
}
