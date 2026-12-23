package io.github.amardeeplakshkar.graveclient

enum class BackendUrl(private val defaultUrl: String) {
    PRODUCTION(GraveClientEndpoints.DEFAULT_API_URL),
    STAGING(GraveClientEndpoints.DEFAULT_API_URL),
    LOCAL("http://127.0.0.1:8787");

    val url: String get() = OVERRIDE ?: defaultUrl

    override fun toString(): String = url

    companion object {
        private val OVERRIDE: String? =
            System.getProperty("graveclient.apiUrl")?.trim()?.takeIf { it.isNotEmpty() }?.trimEnd('/')
    }
}
