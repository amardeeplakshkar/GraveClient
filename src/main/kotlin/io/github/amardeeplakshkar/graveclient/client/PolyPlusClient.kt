package io.github.amardeeplakshkar.graveclient.client

import io.github.amardeeplakshkar.graveclient.client.lobby.StartupSounds
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.HttpClient
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.engine.cio.CIO
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.ClientRequestException
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.HttpRequestRetry
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.HttpResponseValidator
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.HttpTimeout
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.ServerResponseException
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.defaultRequest
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.plugins.websocket.WebSockets
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.statement.bodyAsText
import io.github.amardeeplakshkar.graveclient.libs.ktor.client.statement.request
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.HttpMethod
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.HttpStatusCode
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.Url
import io.github.amardeeplakshkar.graveclient.libs.ktor.http.userAgent
import io.github.amardeeplakshkar.graveclient.libs.ktor.serialization.kotlinx.json.json
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import io.github.amardeeplakshkar.graveclient.PolyPlusConstants
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CapeResolver
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CosmeticAssetCache
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CosmeticCatalog
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CosmeticLoadProgress
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CosmeticService
import io.github.amardeeplakshkar.graveclient.client.cosmetics.CosmeticSync
import io.github.amardeeplakshkar.graveclient.client.cosmetics.moments.Moments
import io.github.amardeeplakshkar.graveclient.client.cosmetics.sets.DiscoveredBonuses
import io.github.amardeeplakshkar.graveclient.client.featured.FeaturedServers
import io.github.amardeeplakshkar.graveclient.client.features.AdaptiveBlurDefaults
import io.github.amardeeplakshkar.graveclient.client.features.AdvancedModCards
import io.github.amardeeplakshkar.graveclient.client.features.BadMods
import io.github.amardeeplakshkar.graveclient.client.features.DefaultModOrder
import io.github.amardeeplakshkar.graveclient.client.features.PylonRawInput
import io.github.amardeeplakshkar.graveclient.client.features.DefaultSettings
import io.github.amardeeplakshkar.graveclient.client.features.GenericModNames
import io.github.amardeeplakshkar.graveclient.client.features.AfkProfiler
import io.github.amardeeplakshkar.graveclient.client.features.JvmAdvisor
import io.github.amardeeplakshkar.graveclient.client.features.PerfTelemetry
import io.github.amardeeplakshkar.graveclient.client.features.StartupTimeNotice
import io.github.amardeeplakshkar.graveclient.client.features.ModpackDiff
import io.github.amardeeplakshkar.graveclient.client.features.OnboardingFeatures
import io.github.amardeeplakshkar.graveclient.client.gui.PauseMenuPanel
import io.github.amardeeplakshkar.graveclient.client.gui.VanillaMenuButton
import io.github.amardeeplakshkar.graveclient.client.gui.WheelOverlay
import io.github.amardeeplakshkar.graveclient.client.ping.PingReplay
import io.github.amardeeplakshkar.graveclient.client.gui.pausescreen.PauseMediaHold
import io.github.amardeeplakshkar.graveclient.client.gui.preview.PlayerPreviewRenderer
import io.github.amardeeplakshkar.graveclient.client.host.HostWorldManager
import io.github.amardeeplakshkar.graveclient.client.launcher.SessionAccounts
import io.github.amardeeplakshkar.graveclient.client.launcher.SessionRefresh
import io.github.amardeeplakshkar.graveclient.client.legal.LegalDocuments
import io.github.amardeeplakshkar.graveclient.client.network.http.MinecraftLoginGate
import io.github.amardeeplakshkar.graveclient.client.network.http.PolyAuthorization
import io.github.amardeeplakshkar.graveclient.client.network.http.isSignInBlocked
import io.github.amardeeplakshkar.graveclient.client.network.p2p.P2PSessionManager
import io.github.amardeeplakshkar.graveclient.client.network.websocket.PolyConnection
import io.github.amardeeplakshkar.graveclient.client.network.websocket.ServerboundPacket
import io.github.amardeeplakshkar.graveclient.client.pets.PetManager
import io.github.amardeeplakshkar.graveclient.client.privacy.PrivacyEnforcement
import io.github.amardeeplakshkar.graveclient.client.privacy.PrivacyGate
import io.github.amardeeplakshkar.graveclient.client.privacy.RichTextPrivacy
import io.github.amardeeplakshkar.graveclient.client.social.DiscordLink
import io.github.amardeeplakshkar.graveclient.client.social.FriendsRepository
import io.github.amardeeplakshkar.graveclient.client.social.GroupsRepository
import io.github.amardeeplakshkar.graveclient.client.social.SessionsRepository
import io.github.amardeeplakshkar.graveclient.client.party.Parties
import io.github.amardeeplakshkar.graveclient.client.party.PartyRepository
import io.github.amardeeplakshkar.graveclient.client.stats.PlaySessions
import io.github.amardeeplakshkar.graveclient.client.status.StatusPage
import io.github.amardeeplakshkar.graveclient.client.utils.ClientPlatform
import io.github.amardeeplakshkar.graveclient.client.utils.runSuspendCatching
import io.github.amardeeplakshkar.graveclient.privacy.PrivacyConsent
import io.github.amardeeplakshkar.graveclient.server.ServerIntegration
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import io.github.amardeeplakshkar.graveclient.client.gui.PolyPlusOneConfigIntegration
import io.github.amardeeplakshkar.graveclient.client.gui.registerPolyPlusPixelIcons
import io.github.amardeeplakshkar.graveclient.client.gui.screens.settings.OneClientSettingsPages
import io.github.amardeeplakshkar.graveclient.client.gui.screens.settings.ArgentumSettingsPages
import io.github.amardeeplakshkar.graveclient.client.gui.screens.settings.SodiumSettingsPages
import io.github.amardeeplakshkar.graveclient.client.gui.widgets.ShellWidgetRegistry
import io.github.amardeeplakshkar.graveclient.compat.GenderModCompat
import io.github.amardeeplakshkar.graveclient.compat.NewProfileDefaults

//? if wwaypoints
//import io.github.amardeeplakshkar.graveclient.compat.WWaypointsCompat
//? if > 1.8.9
import io.github.amardeeplakshkar.graveclient.compat.WaveyCapesCompat

//? if >= 1.21.11 {
import io.github.amardeeplakshkar.graveclient.client.gui.panorama.CustomPanorama
//?}

//? if < 1.21.4 && > 1.8.9
/*import io.github.amardeeplakshkar.graveclient.client.lobby.LobbyPipelines*/

object PolyPlusClient {
    private val LOGGER = LogManager.getLogger(PolyPlusConstants.NAME)
    private val cosmeticsRefreshInProgress = AtomicBoolean(false)
    private val cosmeticsRefreshQueued = AtomicBoolean(false)

    private val EXCEPTION_HANDLER = CoroutineExceptionHandler { _, throwable ->
        LOGGER.error("Uncaught exception in GraveClient coroutine", throwable)
    }

    @JvmField val SCOPE = CoroutineScope(SupervisorJob() + Dispatchers.Default + EXCEPTION_HANDLER)

    @JvmField val JSON = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @JvmField val HTTP = HttpClient(CIO) {
        defaultRequest {
            userAgent("${PolyPlusConstants.NAME}/${PolyPlusConstants.VERSION}")
        }

        install(ContentNegotiation) {
            json(JSON)
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }

        install(HttpRequestRetry) {
            maxRetries = 2
            retryIf { _, _ -> false }
            retryOnExceptionIf { request, cause ->
                cause is IOException && (request.method == HttpMethod.Get || request.method == HttpMethod.Head)
            }
            constantDelay(millis = 250, randomizationMs = 250)
        }

        install(WebSockets) {
            pingIntervalMillis = 15_000
        }

        install(PrivacyGate)

        HttpResponseValidator {
            validateResponse { response ->
                val status = response.status
                // Only 4xx and 5xx are failures 1xx like the 101 WebSocket upgrade and 3xx are not
                if (status.value < HttpStatusCode.BadRequest.value) return@validateResponse
                if (status == HttpStatusCode.Unauthorized) return@validateResponse
                if (response.request.url.host != apiHost()) return@validateResponse

                val text = runSuspendCatching { response.bodyAsText() }.getOrDefault("")
                throw if (status.value >= 500) {
                    ServerResponseException(response, text)
                } else {
                    ClientRequestException(response, text)
                }
            }
        }
    }

    private fun apiHost(): String? =
        runCatching { Url(PolyPlusConfig.apiUrl.url).host }.getOrNull()

    private inline fun step(name: String, block: () -> Unit) {
        runCatching(block).onFailure { error ->
            LOGGER.error("GraveClient init step '{}' failed; continuing without it", name, error)
        }
    }

    fun initialize() {
        step("sentry") { PolyPlusSentry.initialize() }
        step("crash outcome tracker") { CrashOutcomeTracker.installHeartbeat() }
        // Disabled in GraveClient: no analytics/crash log upload server
        // step("crash log upload") { SCOPE.launch(Dispatchers.IO) { PolyPlusCrashLogUploader.uploadPending() } }
        step("pause screen config preload") { PolyPlusPauseConfig.preload() }
        step("lobby config preload") { PolyPlusLobbyConfig.preload() }
        step("party config preload") { PolyPlusPartyConfig.preload() }
        step("config preload") { PolyPlusConfig.preload() }
        step("server integration") { ServerIntegration.initialize() }
        step("socials keybind migration") { PolyPlusConfig.migrateSocialsKeybind() }
        step("window title") { OneClientWindowTitle.refresh() }
        step("main menu config preload") { PolyPlusMainMenuConfig.preload() }
        step("screens config preload") { PolyPlusScreensConfig.preload() }
        step("startup sounds") { StartupSounds.prepare() }
        step("cosmetics config preload") { PolyPlusCosmeticsConfig.preload() }
        step("pylon raw input") { PylonRawInput.initialize() }
        step("controller actions") { PolyPlusControllers.initialize() }
        step("privacy enforcement") { PrivacyEnforcement.initialize() }
        step("legal documents") {
            if (PrivacyConsent.state() == PrivacyConsent.State.ACCEPTED && !PrivacyConsent.managedByLauncher) {
                SCOPE.launch(Dispatchers.IO) { LegalDocuments.load() }
            }
        }
        step("rich text privacy") { RichTextPrivacy.warmUp() }
        step("default settings") { DefaultSettings.initialize() }
        step("new profile defaults") { NewProfileDefaults.initialize() }
        step("pixel icons") { registerPolyPlusPixelIcons() }
        step("oneconfig ui") { PolyPlusOneConfigIntegration.register() }
        step("sodium settings") { SodiumSettingsPages.register() }
        step("argentum settings") { ArgentumSettingsPages.register() }
        step("oneclient settings") { OneClientSettingsPages.register() }
        step("widgets") { ShellWidgetRegistry.registerBuiltIns() }
        step("default mod order") { DefaultModOrder.initialize() }
        step("advanced mod cards") { AdvancedModCards.initialize() }
        step("mod order refresh") { DefaultModOrder.refresh() }
        step("generic mod names") { GenericModNames.initialize() }
        step("onboarding") { OnboardingFeatures.initialize() }
        //? if < 1.21.4 && > 1.8.9
        /*step("lobby shaders") { LobbyPipelines.register() }*/
        step("adaptive blur") { AdaptiveBlurDefaults.initialize() }
        step("jvm advisor") { JvmAdvisor.initialize() }
        // Disabled in GraveClient: zero telemetry/analytics beyond opt-in Sentry DSN
        // step("performance telemetry") { PerfTelemetry.initialize() }
        // step("afk profiler") { AfkProfiler.initialize() }
        step("startup time notice") { StartupTimeNotice.register() }
        // step("modpack diff") { ModpackDiff.logAsync() }
        // step("bad mods") { BadMods.checkAsync() }
        step("login gate") { MinecraftLoginGate.register() }
        step("session refresh") { SessionRefresh.register() }
        step("featured servers") { FeaturedServers.warmUp() }
        step("graveclient cosmetics api") { io.github.amardeeplakshkar.graveclient.client.cosmetics.GraveClientCosmeticsApi.initialize() }
        step("update check") { GraveClientUpdater.checkAsync() }
        // Disabled in GraveClient: removed status page / moments
        // step("status page") { StatusPage.start() }
        // step("moments") { Moments.initialize() }
        step("gender mod compat") { GenderModCompat.initialize() }
        //? if wwaypoints
        //step("wwaypoints compat") { WWaypointsCompat.initialize() }
        //? if > 1.8.9
        step("wavey capes compat") { WaveyCapesCompat.register() }

        //? if >= 1.21.1 || = 1.8.9
        step("early init CosmeticSync") { CosmeticSync.earlyInitialize() }
        // Disabled in GraveClient: friends, groups, chat, sessions, P2P/EOS hosting, parties, voice
        // step("early init FriendsRepository") { FriendsRepository.earlyInitialize() }
        // step("early init GroupsRepository") { GroupsRepository.earlyInitialize() }
        // step("early init SessionsRepository") { SessionsRepository.earlyInitialize() }
        // step("early init P2PSessionManager") { P2PSessionManager.earlyInitialize() }
        // step("parties") { Parties.initialize() }
        step("wheel replay") { WheelOverlay.registerReplay() }
        step("ping replay") { PingReplay.register() }
        step("cape refresh") { CapeResolver.register() }

        //? if >= 1.21.1 || = 1.8.9
        step("pets") { PetManager.register() }
        //? if = 1.21.1 || >= 1.21.8
        step("player preview") { PlayerPreviewRenderer.initialize() }
        step("vanilla menu button") { VanillaMenuButton.register() }
        step("pause menu panel") { PauseMenuPanel.register() }
        step("pause media") { PauseMediaHold.initialize() }

        // Disabled in GraveClient: WebSocket realtime removed (uses REST Worker API instead)
        // step("websocket") { ... }

        step("session accounts") { SessionAccounts.capture() }
        // step("play sessions") { PlaySessions.initialize() }

        step("cosmetics prefetch") { refreshCosmetics() }
        step("commands") { PolyPlusCommands.register() }
        // Disabled in GraveClient: world hosting / EOS removed
        // step("host world") { HostWorldManager.registerLanPublishHook() }
        //? if >= 1.21.11
        step("panorama") { CustomPanorama.initialize() }
    }

    // Full reset of auth caches and API data
    fun refresh() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        LOGGER.info("Refreshing GraveClient Client...")

        SCOPE.launch {
            runSuspendCatching { PolyAuthorization.reset() }

            runCatching {
                CosmeticCatalog.reset()
                CosmeticAssetCache.reset()
            }
            runCatching { DiscoveredBonuses.syncAccount() }

            runCatching { FeaturedServers.refresh(force = true) }
            runSuspendCatching { io.github.amardeeplakshkar.graveclient.client.cosmetics.GraveClientCosmeticsApi.refreshCatalog() }

            refreshCosmeticsInternal()
        }
    }

    // Refetches cosmetics without wiping auth or caches
    fun refreshCosmetics() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        if (!cosmeticsRefreshInProgress.compareAndSet(false, true)) {
            cosmeticsRefreshQueued.set(true)
            return
        }

        SCOPE.launch {
            try {
                do refreshCosmeticsInternal() while (cosmeticsRefreshQueued.getAndSet(false))
            } finally {
                cosmeticsRefreshInProgress.set(false)
            }
            if (cosmeticsRefreshQueued.get()) refreshCosmetics()
        }
    }

    // Covers a command running before the join refresh finishes
    fun refreshCosmeticsIfNeeded() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        if (CosmeticCatalog.ownedIds().isNotEmpty() || CosmeticCatalog.allDefinitions().isNotEmpty()) {
            CosmeticLoadProgress.markLoaded()
            return
        }
        refreshCosmetics()
    }

    private suspend fun refreshCosmeticsInternal() {
        LOGGER.info("Refreshing cosmetics catalog and player data...")
        CosmeticLoadProgress.beginRefresh()

        try {
            runSuspendCatching { CosmeticCatalog.refreshCatalog() }
                .onFailure { LOGGER.error("Cosmetic catalog refresh failed", it) }
            runSuspendCatching { CosmeticCatalog.refreshPlayer().getOrThrow() }
                .onFailure { if (!it.isSignInBlocked()) LOGGER.error("Player cosmetics refresh failed", it) }
            //? if >= 1.21.1 {
            runSuspendCatching { CosmeticService.syncLocalActive() }
                .onFailure { LOGGER.error("Local active cosmetics sync failed", it) }
            //?} else {
            /*CosmeticCatalog.applyRemoteEquipped(ClientPlatform.localPlayerUuid(), CosmeticCatalog.localEquipped().equipped)
            runCatching { CosmeticSync.applyLocalActiveFromCatalog() }
                .onFailure { LOGGER.error("Local active cosmetics apply failed", it) }
            CosmeticService.syncLocalPalettes()
            *///?}
        } finally {
            CosmeticLoadProgress.onMetadataComplete()
        }
    }
}
