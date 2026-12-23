package io.github.amardeeplakshkar.graveclient.client.network.http

import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.setBody
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.ContentType
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.contentType
import io.github.amardeeplakshkar.graveclient.PolyPlusConstants
import io.github.amardeeplakshkar.graveclient.client.PolyPlusClient
import io.github.amardeeplakshkar.graveclient.client.PolyPlusConfig
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.CreateSessionRequest
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.SessionInvite
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.SessionResponse
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.UpdateSessionRequest
import io.github.amardeeplakshkar.graveclient.client.utils.runSuspendCatching

object SessionsApi {
    suspend fun create(eosSessionId: String? = null): Result<SessionResponse> =
        PolyPlusClient.HTTP.postBodyAuthorized("${PolyPlusConfig.apiUrl}/sessions") {
            contentType(ContentType.Application.Json)
            setBody(CreateSessionRequest(eosSessionId, PolyPlusConstants.MINECRAFT_VERSION, PolyPlusConstants.LOADER))
        }

    suspend fun updateEosSessionId(sessionId: String, eosSessionId: String): Result<SessionResponse> =
        PolyPlusClient.HTTP.patchBodyAuthorized("${PolyPlusConfig.apiUrl}/sessions/$sessionId") {
            contentType(ContentType.Application.Json)
            setBody(UpdateSessionRequest(eosSessionId))
        }

    suspend fun close(sessionId: String): Result<Unit> = runSuspendCatching {
        PolyPlusClient.HTTP.deleteAuthorized("${PolyPlusConfig.apiUrl}/sessions/$sessionId")
        Unit
    }

    suspend fun invite(sessionId: String, player: String): Result<SessionInvite> =
        PolyPlusClient.HTTP.postBodyAuthorized("${PolyPlusConfig.apiUrl}/sessions/$sessionId/invites/$player")

    suspend fun incomingInvites(): Result<List<SessionInvite>> =
        PolyPlusClient.HTTP.getBodyAuthorized("${PolyPlusConfig.apiUrl}/sessions/invites/incoming")

    suspend fun acceptInvite(inviteId: Int): Result<Unit> = runSuspendCatching {
        PolyPlusClient.HTTP.postAuthorized("${PolyPlusConfig.apiUrl}/sessions/invites/$inviteId/accept")
        Unit
    }

    suspend fun declineInvite(inviteId: Int): Result<Unit> = runSuspendCatching {
        PolyPlusClient.HTTP.postAuthorized("${PolyPlusConfig.apiUrl}/sessions/invites/$inviteId/decline")
        Unit
    }
}
