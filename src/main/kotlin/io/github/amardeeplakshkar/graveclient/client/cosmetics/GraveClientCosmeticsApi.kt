package io.github.amardeeplakshkar.graveclient.client.cosmetics

import io.github.amardeeplakshkar.graveclient.GraveClientEndpoints
import io.github.amardeeplakshkar.graveclient.PolyPlusConstants
import io.github.amardeeplakshkar.graveclient.client.PolyPlusClient
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.get
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.post
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.put
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.request.setBody
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.statement.bodyAsText
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.ContentType
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.contentType
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.isSuccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import java.io.File
import java.security.SecureRandom
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Serializable
data class GraveCatalogItem(
    val id: String,
    val name: String,
    val slot: String,
    @SerialName("texture_url") val textureUrl: String,
    @SerialName("model_url") val modelUrl: String? = null,
    val animated: Boolean = false,
)

@Serializable
data class GraveCatalog(
    val version: Int = 1,
    val items: List<GraveCatalogItem> = emptyList(),
)

@Serializable
data class GraveEquippedResponse(
    val uuid: String,
    val equipped: Map<String, String> = emptyMap(),
)

@Serializable
data class GraveBatchRequest(
    val uuids: List<String>,
)

@Serializable
data class GraveBatchResponse(
    val players: Map<String, Map<String, String>> = emptyMap(),
)

@Serializable
data class GravePutEquippedRequest(
    val username: String,
    val serverId: String,
    val equipped: Map<String, String>,
)

/**
 * Minimal zero-cost cosmetics API client for GraveClient.
 *
 * Talks ONLY to GraveClient's own Cloudflare Worker API (`PUT /v1/equipped`,
 * `GET /v1/equipped/:uuid`, `POST /v1/equipped/batch`) and static catalog CDN.
 *
 * Cosmetics are 100% free — everyone owns every item in the catalog.
 */
object GraveClientCosmeticsApi {
    private val LOGGER = LogManager.getLogger("GraveClient/CosmeticsApi")
    private val RANDOM = SecureRandom()

    @Volatile
    var catalog: GraveCatalog = GraveCatalog()
        private set

    private val equippedCache = ConcurrentHashMap<UUID, Map<String, String>>()

    private val catalogCacheFile: File
        get() = File(FabricLoader.getInstance().gameDir.toFile(), "graveclient/catalog_cache.json")

    fun initialize() {
        loadCachedCatalog()
        PolyPlusClient.SCOPE.launch(Dispatchers.IO) {
            refreshCatalog()
        }
    }

    fun getCachedEquipped(uuid: UUID): Map<String, String> = equippedCache[uuid].orEmpty()

    /** Every item is unlocked and free in GraveClient. */
    fun isOwned(@Suppress("UNUSED_PARAMETER") cosmeticId: String): Boolean = true

    private fun loadCachedCatalog() {
        runCatching {
            val file = catalogCacheFile
            if (!file.isFile) return
            val parsed = PolyPlusClient.JSON.decodeFromString(GraveCatalog.serializer(), file.readText())
            catalog = parsed
            LOGGER.info("Loaded cached GraveClient catalog v{} ({} items)", parsed.version, parsed.items.size)
        }.onFailure {
            LOGGER.debug("Could not load cached cosmetics catalog", it)
        }
    }

    suspend fun refreshCatalog(): Result<GraveCatalog> = runCatching {
        val url = GraveClientEndpoints.catalogUrl
        val resp = PolyPlusClient.HTTP.get(url)
        check(resp.status.isSuccess()) { "Catalog fetch returned HTTP ${resp.status}" }
        val text = resp.bodyAsText()
        val parsed = PolyPlusClient.JSON.decodeFromString(GraveCatalog.serializer(), text)
        if (parsed.version >= catalog.version || catalog.items.isEmpty()) {
            catalog = parsed
            runCatching {
                val target = catalogCacheFile
                target.parentFile?.mkdirs()
                target.writeText(text)
            }
            LOGGER.info("Updated GraveClient catalog to v{} ({} items)", parsed.version, parsed.items.size)
        }
        parsed
    }.onFailure {
        LOGGER.debug("Could not refresh cosmetics catalog from {}: {}", GraveClientEndpoints.catalogUrl, it.message)
    }

    suspend fun fetchEquipped(uuid: UUID): Result<Map<String, String>> = runCatching {
        val resp = PolyPlusClient.HTTP.get(GraveClientEndpoints.equippedGetUrl(uuid.toString()))
        check(resp.status.isSuccess()) { "GET /v1/equipped returned HTTP ${resp.status}" }
        val body = PolyPlusClient.JSON.decodeFromString(GraveEquippedResponse.serializer(), resp.bodyAsText())
        equippedCache[uuid] = body.equipped
        body.equipped
    }

    suspend fun fetchBatch(uuids: List<UUID>): Result<Map<UUID, Map<String, String>>> = runCatching {
        if (uuids.isEmpty()) return@runCatching emptyMap()
        val payload = PolyPlusClient.JSON.encodeToString(
            GraveBatchRequest.serializer(),
            GraveBatchRequest(uuids.take(128).map(UUID::toString)),
        )
        val resp = PolyPlusClient.HTTP.post(GraveClientEndpoints.equippedBatchUrl) {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
        check(resp.status.isSuccess()) { "POST /v1/equipped/batch returned HTTP ${resp.status}" }
        val body = PolyPlusClient.JSON.decodeFromString(GraveBatchResponse.serializer(), resp.bodyAsText())
        val mapped = buildMap<UUID, Map<String, String>> {
            for ((k, v) in body.players) {
                runCatching { UUID.fromString(k) }.getOrNull()?.let { uuid ->
                    put(uuid, v)
                    equippedCache[uuid] = v
                }
            }
        }
        mapped
    }

    /**
     * Authenticates via standard Mojang session-server `joinServer` / `hasJoined` flow
     * (no accounts, no passwords, no email) and persists equipped cosmetic IDs per slot.
     */
    suspend fun saveEquipped(equipped: Map<String, String>): Result<Map<String, String>> = runCatching {
        val mc = Minecraft.getInstance()
        val user = mc.user
        val username = user.name
        val serverIdBytes = ByteArray(16).also(RANDOM::nextBytes)
        val serverId = "graveclient-" + serverIdBytes.joinToString("") { "%02x".format(it) }

        // Standard Mojang proof-of-identity call (only for authenticated online sessions).
        mc.services().sessionService().joinServer(user.profileId, user.accessToken, serverId)

        val payload = PolyPlusClient.JSON.encodeToString(
            GravePutEquippedRequest.serializer(),
            GravePutEquippedRequest(username = username, serverId = serverId, equipped = equipped),
        )
        val resp = PolyPlusClient.HTTP.put(GraveClientEndpoints.equippedPutUrl) {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
        check(resp.status.isSuccess()) { "PUT /v1/equipped returned HTTP ${resp.status}: ${resp.bodyAsText()}" }
        val body = PolyPlusClient.JSON.decodeFromString(GraveEquippedResponse.serializer(), resp.bodyAsText())
        equippedCache[user.profileId] = body.equipped
        LOGGER.info("Saved {} equipped cosmetics via {} v{}", body.equipped.size, PolyPlusConstants.NAME, PolyPlusConstants.VERSION)
        body.equipped
    }
}
