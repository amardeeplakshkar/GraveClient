package io.github.amardeeplakshkar.graveclient.client.privacy

import io.github.amardeeplakshkar.graveclient.GraveClientEndpoints
import io.github.amardeeplakshkar.graveclient.client.PolyPlusConfig
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.api.createClientPlugin
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.Url
import io.github.amardeeplakshkar.graveclient.privacy.PrivacyConsent

class OnlineServicesDisabledException(url: String) : IllegalStateException(
    "GraveClient online features are disabled (Terms of Service / Privacy Policy not accepted): $url",
) {
    override fun fillInStackTrace(): Throwable = this
}

fun isGraveClientHost(host: String, backendHost: String?): Boolean {
    val normalized = host.lowercase().trimEnd('.')
    if (normalized == backendHost?.lowercase()?.trimEnd('.')) return true
    return GraveClientEndpoints.isGraveClientHost(normalized)
}

/** Backwards-compatible helper name for existing callers/tests. */
fun isPolyfrostHost(host: String, backendHost: String?): Boolean =
    isGraveClientHost(host, backendHost)

private fun backendHost(): String? =
    runCatching { Url(PolyPlusConfig.apiUrl.url).host }.getOrNull()

val PrivacyGate = createClientPlugin("GraveClientPrivacyGate") {
    onRequest { request, _ ->
        if (!isGraveClientHost(request.url.host, backendHost())) return@onRequest
        if (!PrivacyConsent.allowsOnlineServices()) {
            throw OnlineServicesDisabledException(request.url.buildString())
        }
    }
}
