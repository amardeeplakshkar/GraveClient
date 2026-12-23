package io.github.amardeeplakshkar.graveclient.client

import io.github.amardeeplakshkar.graveclient.GraveClientEndpoints
import io.github.amardeeplakshkar.graveclient.PolyPlusConstants
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.get
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.header
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.statement.bodyAsText
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.apache.logging.log4j.LogManager
import org.polyfrost.oneconfig.api.notifications.v1.Notifications

@Serializable
private data class GitHubLatestRelease(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("html_url") val htmlUrl: String = GraveClientEndpoints.RELEASES_PAGE_URL,
)

/**
 * Lightweight zero-cost update checker backed by GitHub Releases.
 * Checks once per game launch; sends zero user data or telemetry.
 */
object GraveClientUpdater {
    private val LOGGER = LogManager.getLogger("GraveClient/Updater")

    @Volatile
    var latestVersion: String? = null
        private set

    fun checkAsync() {
        PolyPlusClient.SCOPE.launch(Dispatchers.IO) {
            runCatching {
                val resp = PolyPlusClient.HTTP.get(GraveClientEndpoints.UPDATE_MANIFEST_URL) {
                    header("Accept", "application/vnd.github+json")
                }
                if (!resp.status.isSuccess()) return@runCatching
                val release = PolyPlusClient.JSON.decodeFromString(GitHubLatestRelease.serializer(), resp.bodyAsText())
                val remote = release.tagName.trim().removePrefix("v")
                if (remote.isEmpty()) return@runCatching
                latestVersion = remote
                val local = PolyPlusConstants.VERSION.substringBefore('+')
                if (isNewer(remote, local)) {
                    LOGGER.info("GraveClient update available: {} (current: {})", remote, local)
                    Notifications.info(
                        "GraveClient Update",
                        "Version $remote is available (you have $local).",
                    )
                }
            }.onFailure {
                LOGGER.debug("Update check skipped: {}", it.message)
            }
        }
    }

    internal fun isNewer(remote: String, local: String): Boolean {
        val r = remote.split('.').mapNotNull { it.toIntOrNull() }
        val l = local.split('.').mapNotNull { it.toIntOrNull() }
        if (r.isEmpty() || l.isEmpty()) return false
        val len = maxOf(r.size, l.size)
        for (i in 0 until len) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv != lv) return rv > lv
        }
        return false
    }
}
