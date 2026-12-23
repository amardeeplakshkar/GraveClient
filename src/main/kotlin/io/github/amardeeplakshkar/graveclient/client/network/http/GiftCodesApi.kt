package io.github.amardeeplakshkar.graveclient.client.network.http

import io.github.amardeeplakshkar.graveclient.client.PolyPlusClient
import io.github.amardeeplakshkar.graveclient.client.PolyPlusConfig
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.EventGrant
import io.github.amardeeplakshkar.graveclient.client.network.http.responses.RedeemGiftCodeRequest
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.setBody
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.ContentType
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.contentType

object GiftCodesApi {
    suspend fun redeem(code: String): Result<List<EventGrant>> =
        PolyPlusClient.HTTP.postBodyAuthorized("${PolyPlusConfig.apiUrl}/v1/gift-codes/redeem") {
            contentType(ContentType.Application.Json)
            setBody(RedeemGiftCodeRequest(code))
        }
}
