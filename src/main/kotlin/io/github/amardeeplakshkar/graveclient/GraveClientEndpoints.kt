package io.github.amardeeplakshkar.graveclient

/**
 * Central endpoint registry for GraveClient (zero-cost hosting only).
 * Every host can be overridden via JVM system properties for local dev/testing.
 *
 * ZERO Polyfrost services are contacted at runtime.
 */
object GraveClientEndpoints {
    /**
     * Cloudflare Worker equipped-cosmetics API base URL.
     * TODO(GraveClient): Replace placeholder subdomain after running `wrangler deploy` in backend/.
     * Override at runtime with `-Dgraveclient.apiUrl=http://127.0.0.1:8787`.
     */
    const val DEFAULT_API_URL = "https://graveclient-api.YOUR_SUBDOMAIN.workers.dev"

    /**
     * Static data base URL (GitHub Pages / Cloudflare Pages).
     * Hosts `servers.json`, `news.json`, `legal/tos.json`, `catalog.json`.
     * Override at runtime with `-Dgraveclient.dataUrl=...`.
     */
    const val DEFAULT_DATA_URL = "https://amardeeplakshkar.github.io/GraveClient/data"

    /**
     * Static cosmetics catalog & texture assets base URL (R2 / GitHub + jsDelivr).
     * Override at runtime with `-Dgraveclient.assetsUrl=...`.
     */
    const val DEFAULT_ASSETS_URL = "https://cdn.jsdelivr.net/gh/amardeeplakshkar/GraveClient@main/static/cosmetics"

    /**
     * GitHub Releases update manifest endpoint (free, no server needed).
     */
    const val UPDATE_MANIFEST_URL = "https://api.github.com/repos/amardeeplakshkar/GraveClient/releases/latest"
    const val RELEASES_PAGE_URL = "https://github.com/amardeeplakshkar/GraveClient/releases"

    const val WEBSITE_URL = "https://github.com/amardeeplakshkar/GraveLauncher"
    const val DISCORD_URL = "https://discord.gg/rJesHHzD7B"

    val apiBaseUrl: String
        get() = (System.getProperty("graveclient.apiUrl")?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_API_URL)
            .trimEnd('/')

    val dataBaseUrl: String
        get() = (System.getProperty("graveclient.dataUrl")?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_DATA_URL)
            .trimEnd('/')

    val assetsBaseUrl: String
        get() = (System.getProperty("graveclient.assetsUrl")?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_ASSETS_URL)
            .trimEnd('/')

    val equippedPutUrl: String get() = "$apiBaseUrl/v1/equipped"
    fun equippedGetUrl(uuid: String): String = "$apiBaseUrl/v1/equipped/$uuid"
    val equippedBatchUrl: String get() = "$apiBaseUrl/v1/equipped/batch"

    val catalogUrl: String get() = "$assetsBaseUrl/catalog.json"
    val featuredServersUrl: String get() = "$dataBaseUrl/servers.json"
    val newsUrl: String get() = "$dataBaseUrl/news.json"
    val tosUrl: String get() = "$dataBaseUrl/legal/tos.json"
    val termsPageUrl: String get() = "https://amardeeplakshkar.github.io/GraveClient/legal/terms"
    val privacyPageUrl: String get() = "https://amardeeplakshkar.github.io/GraveClient/legal/privacy"

    fun isGraveClientHost(host: String): Boolean {
        val h = host.lowercase().trimEnd('.')
        val apiHost = runCatching { java.net.URI(apiBaseUrl).host }.getOrNull()?.lowercase()?.trimEnd('.')
        val dataHost = runCatching { java.net.URI(dataBaseUrl).host }.getOrNull()?.lowercase()?.trimEnd('.')
        val assetsHost = runCatching { java.net.URI(assetsBaseUrl).host }.getOrNull()?.lowercase()?.trimEnd('.')
        return h == apiHost || h == dataHost || h == assetsHost || h == "api.github.com"
    }
}
