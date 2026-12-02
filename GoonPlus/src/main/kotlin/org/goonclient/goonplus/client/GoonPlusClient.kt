package org.goonclient.goonplus.client

import org.goonclient.goonplus.client.lobby.StartupSounds
import org.goonclient.goonplus.libs.ktor.client.HttpClient
import org.goonclient.goonplus.libs.ktor.client.engine.cio.CIO
import org.goonclient.goonplus.libs.ktor.client.plugins.ClientRequestException
import org.goonclient.goonplus.libs.ktor.client.plugins.HttpRequestRetry
import org.goonclient.goonplus.libs.ktor.client.plugins.HttpResponseValidator
import org.goonclient.goonplus.libs.ktor.client.plugins.HttpTimeout
import org.goonclient.goonplus.libs.ktor.client.plugins.ServerResponseException
import org.goonclient.goonplus.libs.ktor.client.plugins.contentnegotiation.ContentNegotiation
import org.goonclient.goonplus.libs.ktor.client.plugins.defaultRequest
import org.goonclient.goonplus.libs.ktor.client.plugins.websocket.WebSockets
import org.goonclient.goonplus.libs.ktor.client.statement.bodyAsText
import org.goonclient.goonplus.libs.ktor.client.statement.request
import org.goonclient.goonplus.libs.ktor.http.HttpMethod
import org.goonclient.goonplus.libs.ktor.http.HttpStatusCode
import org.goonclient.goonplus.libs.ktor.http.Url
import org.goonclient.goonplus.libs.ktor.http.userAgent
import org.goonclient.goonplus.libs.ktor.serialization.kotlinx.json.json
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.goonclient.goonplus.GoonPlusConstants
import org.goonclient.goonplus.client.cosmetics.CosmeticAssetCache
import org.goonclient.goonplus.client.cosmetics.CosmeticCatalog
import org.goonclient.goonplus.client.cosmetics.CosmeticLoadProgress
import org.goonclient.goonplus.client.cosmetics.CosmeticService
import org.goonclient.goonplus.client.cosmetics.CosmeticSync
import org.goonclient.goonplus.client.featured.FeaturedServers
import org.goonclient.goonplus.client.features.AdaptiveBlurDefaults
import org.goonclient.goonplus.client.features.AdvancedModCards
import org.goonclient.goonplus.client.features.BadMods
import org.goonclient.goonplus.client.features.DefaultModOrder
import org.goonclient.goonplus.client.features.PylonRawInput
import org.goonclient.goonplus.client.features.DefaultSettings
import org.goonclient.goonplus.client.features.GenericModNames
import org.goonclient.goonplus.client.features.JvmAdvisor
import org.goonclient.goonplus.client.features.StartupTimeNotice
import org.goonclient.goonplus.client.features.ModpackDiff
import org.goonclient.goonplus.client.features.OnboardingFeatures
import org.goonclient.goonplus.client.gui.PauseMenuPanel
import org.goonclient.goonplus.client.gui.VanillaMenuButton
import org.goonclient.goonplus.client.gui.preview.PlayerPreviewRenderer
import org.goonclient.goonplus.client.host.HostWorldManager
import org.goonclient.goonplus.client.launcher.SessionAccounts
import org.goonclient.goonplus.client.launcher.SessionRefresh
import org.goonclient.goonplus.client.legal.LegalDocuments
import org.goonclient.goonplus.client.network.http.MinecraftLoginGate
import org.goonclient.goonplus.client.network.http.GoonAuthorization
import org.goonclient.goonplus.client.network.p2p.P2PSessionManager
import org.goonclient.goonplus.client.network.websocket.GoonConnection
import org.goonclient.goonplus.client.network.websocket.ServerboundPacket
//? if > 1.8.9
import org.goonclient.goonplus.client.pets.PetEntities
import org.goonclient.goonplus.client.privacy.PrivacyEnforcement
import org.goonclient.goonplus.client.privacy.PrivacyGate
import org.goonclient.goonplus.client.privacy.RichTextPrivacy
import org.goonclient.goonplus.client.social.DiscordLink
import org.goonclient.goonplus.client.social.FriendsRepository
import org.goonclient.goonplus.client.social.GroupsRepository
import org.goonclient.goonplus.client.serverapi.GoonClientServerApi
import org.goonclient.goonplus.client.social.SessionsRepository
import org.goonclient.goonplus.client.party.Parties
import org.goonclient.goonplus.client.party.PartyRepository
import org.goonclient.goonplus.client.stats.PlaySessions
import org.goonclient.goonplus.client.status.StatusPage
import org.goonclient.goonplus.client.utils.ClientPlatform
import org.goonclient.goonplus.client.utils.runSuspendCatching
import org.goonclient.goonplus.privacy.PrivacyConsent
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.goonclient.goonplus.client.gui.GoonPlusGoonConfigIntegration
import org.goonclient.goonplus.client.gui.registerGoonPlusPixelIcons
import org.goonclient.goonplus.client.gui.screens.settings.GoonClientSettingsPages
import org.goonclient.goonplus.client.gui.screens.settings.ArgentumSettingsPages
import org.goonclient.goonplus.client.gui.screens.settings.SodiumSettingsPages
import org.goonclient.goonplus.client.gui.widgets.ShellWidgetRegistry

//? if wwaypoints
import org.goonclient.goonplus.compat.WWaypointsCompat

//? if >= 1.21.11 {
import org.goonclient.goonplus.client.gui.panorama.CustomPanorama
//?}

//? if < 1.21.4 && > 1.8.9
/*import org.goonclient.goonplus.client.lobby.LobbyPipelines*/

object GoonPlusClient {
    private val LOGGER = LogManager.getLogger(GoonPlusConstants.NAME)
    private val cosmeticsRefreshInProgress = AtomicBoolean(false)
    private val cosmeticsRefreshQueued = AtomicBoolean(false)

    private val EXCEPTION_HANDLER = CoroutineExceptionHandler { _, throwable ->
        LOGGER.error("Uncaught exception in GoonPlus coroutine", throwable)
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
            userAgent("${GoonPlusConstants.NAME}/${GoonPlusConstants.VERSION}")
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
        runCatching { Url(GoonPlusConfig.apiUrl.url).host }.getOrNull()

    private inline fun step(name: String, block: () -> Unit) {
        runCatching(block).onFailure { error ->
            LOGGER.error("GoonPlus init step '{}' failed; continuing without it", name, error)
        }
    }

    fun initialize() {
        step("sentry") { GoonPlusSentry.initialize() }
        step("crash outcome tracker") { CrashOutcomeTracker.installHeartbeat() }
        step("crash log upload") { SCOPE.launch(Dispatchers.IO) { GoonPlusCrashLogUploader.uploadPending() } }
        step("pause screen config preload") { GoonPlusPauseConfig.preload() }
        step("lobby config preload") { GoonPlusLobbyConfig.preload() }
        step("party config preload") { GoonPlusPartyConfig.preload() }
        step("config preload") { GoonPlusConfig.preload() }
        step("main menu config preload") { GoonPlusMainMenuConfig.preload() }
        step("screens config preload") { GoonPlusScreensConfig.preload() }
        step("startup sounds") { StartupSounds.prepare() }
        step("cosmetics config preload") { GoonPlusCosmeticsConfig.preload() }
        step("pylon raw input") { PylonRawInput.initialize() }
        step("privacy enforcement") { PrivacyEnforcement.syncConfig() }
        step("legal documents") {
            if (PrivacyConsent.state() == PrivacyConsent.State.ACCEPTED && !PrivacyConsent.managedByLauncher) {
                SCOPE.launch(Dispatchers.IO) { LegalDocuments.load() }
            }
        }
        step("rich text privacy") { RichTextPrivacy.warmUp() }
        step("default settings") { DefaultSettings.initialize() }
        step("pixel icons") { registerGoonPlusPixelIcons() }
        step("goonconfig ui") { GoonPlusGoonConfigIntegration.register() }
        step("sodium settings") { SodiumSettingsPages.register() }
        step("argentum settings") { ArgentumSettingsPages.register() }
        step("goonclient settings") { GoonClientSettingsPages.register() }
        step("widgets") { ShellWidgetRegistry.registerBuiltIns() }
        step("default mod order") { DefaultModOrder.initialize() }
        step("advanced mod cards") { AdvancedModCards.initialize() }
        step("generic mod names") { GenericModNames.initialize() }
        step("onboarding") { OnboardingFeatures.initialize() }
        //? if < 1.21.4 && > 1.8.9
        /*step("lobby shaders") { LobbyPipelines.register() }*/
        step("adaptive blur") { AdaptiveBlurDefaults.initialize() }
        step("jvm advisor") { JvmAdvisor.initialize() }
        step("startup time notice") { StartupTimeNotice.register() }
        step("modpack diff") { ModpackDiff.logAsync() }
        step("bad mods") { BadMods.checkAsync() }
        step("login gate") { MinecraftLoginGate.register() }
        step("session refresh") { SessionRefresh.register() }
        step("featured servers") { FeaturedServers.warmUp() }
        step("status page") { StatusPage.start() }
        step("goonclient server api") { GoonClientServerApi.initialize() }
        //? if wwaypoints
        step("wwaypoints compat") { WWaypointsCompat.initialize() }

        //? if >= 1.21.1 || = 1.8.9
        step("early init CosmeticSync") { CosmeticSync.earlyInitialize() }
        step("early init FriendsRepository") { FriendsRepository.earlyInitialize() }
        step("early init GroupsRepository") { GroupsRepository.earlyInitialize() }
        // global chat is disabled for now
        // step("early init GlobalChatRepository") { GlobalChatRepository.earlyInitialize() }
        step("early init SessionsRepository") { SessionsRepository.earlyInitialize() }
        step("early init P2PSessionManager") { P2PSessionManager.earlyInitialize() }
        step("parties") { Parties.initialize() }

        //? if >= 1.21.1
        step("pet entities") { PetEntities.register() }
        //? if = 1.21.1 || >= 1.21.8
        step("player preview") { PlayerPreviewRenderer.initialize() }
        step("vanilla menu button") { VanillaMenuButton.register() }
        step("pause menu panel") { PauseMenuPanel.register() }

        step("websocket") {
            GoonConnection.initialize {
                LOGGER.info("Connected to GoonPlus WebSocket server.")

                SCOPE.launch {
                    GoonConnection.sendPacket(ServerboundPacket.GetActiveCosmetics(ClientPlatform.localPlayerUuid().toString()))
                    //? if >= 1.21.1 || = 1.8.9
                    CosmeticSync.resubscribeVisiblePlayers()
                    if (Minecraft.getInstance().player != null) {
                        refreshCosmetics()
                    }

                    FriendsRepository.refreshAll()
                    GroupsRepository.refreshGroups()
                    // GlobalChatRepository.refreshHistory() // Global chat is disabled for now.
                    SessionsRepository.refreshIncoming()
                    PartyRepository.refresh()
                    DiscordLink.refresh()
                }
            }
        }

        step("session accounts") { SessionAccounts.capture() }
        step("play sessions") { PlaySessions.initialize() }

        step("cosmetics prefetch") { refreshCosmetics() }
        step("commands") { GoonPlusCommands.register() }
        step("host world") { HostWorldManager.registerLanPublishHook() }
        //? if >= 1.21.11
        step("panorama") { CustomPanorama.initialize() }
    }

    // Full reset of auth caches and API data
    fun refresh() {
        if (!PrivacyConsent.allowsOnlineServices()) return
        LOGGER.info("Refreshing GoonPlus Client...")

        SCOPE.launch {
            runSuspendCatching { GoonAuthorization.reset() }

            runCatching {
                CosmeticCatalog.reset()
                CosmeticAssetCache.reset()
            }

            runCatching { GoonConnection.reconnect() }
            runCatching { P2PSessionManager.reconnect() }
            runCatching { FeaturedServers.refresh(force = true) }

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
            runSuspendCatching { CosmeticCatalog.refreshPlayer() }
                .onFailure { LOGGER.error("Player cosmetics refresh failed", it) }
            //? if >= 1.21.1 {
            runSuspendCatching { CosmeticService.syncLocalActive() }
                .onFailure { LOGGER.error("Local active cosmetics sync failed", it) }
            //?} else {
            /*CosmeticCatalog.applyRemoteEquipped(ClientPlatform.localPlayerUuid(), CosmeticCatalog.localEquipped().equipped)
            runCatching { CosmeticSync.applyLocalActiveFromCatalog() }
                .onFailure { LOGGER.error("Local active cosmetics apply failed", it) }
            *///?}
        } finally {
            CosmeticLoadProgress.onMetadataComplete()
        }
    }
}
