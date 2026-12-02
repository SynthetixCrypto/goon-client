package org.goonclient.goonplus.client.cosmetics

import org.goonclient.goonplus.libs.ktor.client.plugins.expectSuccess
import org.goonclient.goonplus.libs.ktor.client.request.get
import org.goonclient.goonplus.libs.ktor.client.request.setBody
import org.goonclient.goonplus.libs.ktor.http.ContentType
import org.goonclient.goonplus.libs.ktor.http.contentType
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.goonclient.goonplus.client.GoonPlusClient
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.network.http.bodyOrThrow
import org.goonclient.goonplus.client.network.http.getBodyAuthorized
import org.goonclient.goonplus.client.network.http.putAuthorized
import org.goonclient.goonplus.client.network.http.responses.BodySlot
import org.goonclient.goonplus.client.network.http.responses.CosmeticDefinition
import org.goonclient.goonplus.client.network.http.responses.CosmeticGroupResponse
import org.goonclient.goonplus.client.network.http.responses.CosmeticList
import org.goonclient.goonplus.client.network.http.responses.CosmeticType
import org.goonclient.goonplus.client.network.http.responses.EquippedCosmetics
import org.goonclient.goonplus.client.network.http.responses.PartialEquippedCosmetics
import org.goonclient.goonplus.client.network.http.responses.PlayerCosmetics
import org.goonclient.goonplus.client.network.http.responses.SetEquippedCosmeticsRequest
import org.goonclient.goonplus.client.utils.ClientPlatform
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.goonclient.goonplus.client.utils.runSuspendCatching

object CosmeticCatalog {
    private val LOGGER = LogManager.getLogger()
    private val lock = Mutex()

    private val cosmeticDefinitions = ConcurrentHashMap<Int, CosmeticDefinition>()
    private val emoteDefinitions = ConcurrentHashMap<Int, CosmeticDefinition>()

    private val groupMeta = ConcurrentHashMap<Int, GroupMeta>()
    private val remoteEquipped = ConcurrentHashMap<UUID, Map<BodySlot, Int>>()
    private val particleColors = ConcurrentHashMap<UUID, Int>()
    private val goonPlusUsers = ConcurrentHashMap.newKeySet<UUID>()
    private var localEquipped: EquippedCosmetics = EquippedCosmetics()
    private var selectedEmoteId: Int? = null
    private var ownedCosmeticIds: Set<Int> = emptySet()
    private var ownedEmoteIds: Set<Int> = emptySet()

    var version by mutableIntStateOf(0)
        private set

    fun getDefinition(id: Int): CosmeticDefinition? = cosmeticDefinitions[id] ?: emoteDefinitions[id]

    fun getCosmeticDefinition(id: Int): CosmeticDefinition? = cosmeticDefinitions[id]

    fun getEmoteDefinition(id: Int): CosmeticDefinition? = emoteDefinitions[id]

    fun allDefinitions(): Collection<CosmeticDefinition> = cosmeticDefinitions.values + emoteDefinitions.values

    fun allEmoteDefinitions(): Collection<CosmeticDefinition> = emoteDefinitions.values

    private fun accountId(uuid: UUID): UUID =
        if (uuid == Minecraft.getInstance().player?.uuid) ClientPlatform.localPlayerUuid() else uuid

    fun getRemoteEquipped(uuid: UUID): Map<BodySlot, Int>? = remoteEquipped[accountId(uuid)]

    fun remoteEquippedIds(): Set<Int> = remoteEquipped.values.flatMapTo(HashSet()) { it.values }

    fun getParticleColor(uuid: UUID): Int? = particleColors[accountId(uuid)]

    fun setParticleColor(uuid: UUID, color: Int) {
        particleColors[uuid] = color
    }

    fun clearParticleColor(uuid: UUID) {
        particleColors.remove(uuid)
    }

    fun isGoonPlusUser(uuid: UUID): Boolean = accountId(uuid) in goonPlusUsers

    fun setGoonPlusUser(uuid: UUID, online: Boolean) {
        if (online) goonPlusUsers.add(uuid) else goonPlusUsers.remove(uuid)
    }

    fun clearGoonPlusUser(uuid: UUID) {
        goonPlusUsers.remove(uuid)
    }

    fun getActiveId(uuid: UUID, slot: BodySlot): Int? =
        remoteEquipped[accountId(uuid)]?.get(slot)

    fun localEquipped(): EquippedCosmetics = localEquipped

    fun selectedEmoteId(): Int? = selectedEmoteId

    fun setSelectedEmote(id: Int?) {
        selectedEmoteId = id?.takeIf { it in ownedEmoteIds }
    }

    fun ownedIds(): Set<Int> = ownedCosmeticIds + ownedEmoteIds

    fun ownedCosmeticIds(): Set<Int> = ownedCosmeticIds

    fun ownedEmoteIds(): Set<Int> = ownedEmoteIds

    suspend fun refreshCatalog() {
        val cosmetics = runSuspendCatching {
            GoonPlusClient.HTTP.get("${GoonPlusConfig.apiUrl}/cosmetics") {
                expectSuccess = true
            }.bodyOrThrow<CosmeticList>()
        }.onFailure { reportCatalogFailure(it) }
            .getOrElse {
                CosmeticLoadProgress.fail(
                    if (isRuntimeMismatch(it)) CosmeticLoadProgress.OUTDATED_RUNTIME else it.message ?: it::class.java.simpleName,
                )
                return
            }
        CosmeticLoadProgress.onCatalogFetched()

        // Drop groups whose type this client version does not recognize
        val knownGroups = cosmetics.contents.filter { it.type != CosmeticType.Unknown }
        val skipped = cosmetics.contents.size - knownGroups.size
        if (skipped > 0) {
            LOGGER.warn("Ignored {} cosmetic group(s) with unknown type/slot", skipped)
        }

        val (emoteGroups, cosmeticGroups) = knownGroups.partition { it.type == CosmeticType.Emote }
        val flattened = cosmeticGroups.flatMap { it.flatten() }
        val flattenedEmotes = emoteGroups.flatMap { it.flatten() }

        lock.withLock {
            cosmeticDefinitions.clear()
            for (definition in flattened) {
                cosmeticDefinitions[definition.id] = definition
            }
            groupMeta.clear()
            for (group in cosmeticGroups) {
                groupMeta[group.id] = group.toMeta()
            }
            emoteDefinitions.clear()
            for (definition in flattenedEmotes) {
                emoteDefinitions[definition.id] = definition
            }
        }

        version++

        LOGGER.info(
            "Loaded {} cosmetic group(s) ({} variant(s)) and {} emote definition(s) from API",
            cosmeticGroups.size,
            flattened.size,
            flattenedEmotes.size,
        )

    }

    internal fun isRuntimeMismatch(error: Throwable): Boolean {
        var cause: Throwable? = error
        while (cause != null) {
            if (cause is LinkageError) return true
            val next = cause.cause
            if (next === cause) break
            cause = next
        }
        return false
    }

    private fun reportCatalogFailure(error: Throwable) {
        if (isRuntimeMismatch(error)) {
            LOGGER.error(
                "Failed to decode the cosmetic catalog: the kotlinx-serialization runtime on the " +
                    "classpath is older than GoonPlus needs. Update fabric-language-kotlin.",
                error,
            )
            return
        }
        LOGGER.error("Failed to fetch cosmetic catalog", error)
    }

    suspend fun refreshPlayer() {
        val player = GoonPlusClient.HTTP
            .getBodyAuthorized<PlayerCosmetics>("${GoonPlusConfig.apiUrl}/cosmetics/player")
            .onFailure { LOGGER.error("Failed to fetch player cosmetics", it) }
            .getOrNull() ?: return

        val ownedGroups = player.owned.filter { it.type != CosmeticType.Unknown }
        val ownedDefs = ownedGroups.flatMap { it.flatten() }
        val equippedKnown = player.equipped.filterKeys { it != BodySlot.Unknown }

        val localUuid = ClientPlatform.localPlayerUuid()
        if (player.particleColor != null) {
            setParticleColor(localUuid, player.particleColor)
        } else {
            clearParticleColor(localUuid)
        }

        val changed = lock.withLock {
            var changed = false
            localEquipped = EquippedCosmetics(equippedKnown)
            ownedCosmeticIds = ownedDefs.map { it.id }.toSet()
            ownedEmoteIds = player.emotes.map { it.id }.toSet()
            selectedEmoteId?.let {
                if (it !in ownedEmoteIds) {
                    selectedEmoteId = null
                }
            }
            for (definition in ownedDefs) {
                if (cosmeticDefinitions.put(definition.id, definition) != definition) changed = true
            }
            for (group in ownedGroups) {
                val meta = group.toMeta()
                if (groupMeta.put(group.id, meta) != meta) changed = true
            }
            for (definition in player.emotes) {
                val emote = definition.asCosmeticDefinition()
                if (emoteDefinitions.put(definition.id, emote) != emote) changed = true
            }
            changed
        }
        if (changed) version++

        //? if >= 1.21.1 || = 1.8.9 {
        val owned = ownedDefs + player.emotes.map { it.asCosmeticDefinition() }
        val equippedIds = equippedKnown.values.toSet()
        val (equipped, rest) = owned.partition { it.id in equippedIds }
        val assetsToken = CosmeticLoadProgress.beginAssets(
            equipped.size * CosmeticAssetCache.PRELOAD_STEPS_PER_DEFINITION,
        )
        GoonPlusClient.SCOPE.launch {
            try {
                runSuspendCatching { CosmeticAssetCache.preloadDefinitions(equipped, trackProgress = true) }
                    .onFailure { LOGGER.error("Failed to preload equipped cosmetic assets", it) }
            } finally {
                CosmeticLoadProgress.onAssetsComplete(assetsToken)
            }
            runSuspendCatching { CosmeticAssetCache.preloadDefinitions(rest) }
                .onFailure { LOGGER.error("Failed to preload owned cosmetic assets", it) }
        }
        //?}
    }

    suspend fun setEquipped(partial: PartialEquippedCosmetics): Result<Unit> = runSuspendCatching {
        GoonPlusClient.HTTP.putAuthorized("${GoonPlusConfig.apiUrl}/cosmetics/player") {
            contentType(ContentType.Application.Json)
            setBody(SetEquippedCosmeticsRequest(partial.equipped))
        }
        Unit
    }.onFailure {
        LOGGER.error("Failed to set equipped cosmetics", it)
    }

    fun applyRemoteActive(uuid: UUID, cosmeticIds: List<Int>) {
        val map = mutableMapOf<BodySlot, Int>()
        for (id in cosmeticIds) {
            val definition = getCosmeticDefinition(id) ?: continue
            val slot = definition.preferredSlot() ?: continue
            map[slot] = id
        }
        applyRemoteEquipped(uuid, map)
    }

    fun applyRemoteEquipped(uuid: UUID, equipment: Map<BodySlot, Int>) {
        val known = equipment.filterKeys { it != BodySlot.Unknown }
        if (known.isEmpty()) {
            remoteEquipped.remove(uuid)
        } else {
            remoteEquipped[uuid] = known
        }
    }

    fun applyRemoteEquippedSlot(uuid: UUID, slot: BodySlot, cosmeticId: Int?) {
        if (slot == BodySlot.Unknown) return
        val next = remoteEquipped[uuid].orEmpty().toMutableMap()
        if (cosmeticId == null) {
            next.remove(slot)
        } else {
            next[slot] = cosmeticId
        }
        applyRemoteEquipped(uuid, next)
    }

    fun removeRemote(uuid: UUID) {
        remoteEquipped.remove(uuid)
        particleColors.remove(uuid)
        goonPlusUsers.remove(uuid)
    }

    // One entry per buyable cosmetic emotes are excluded and have their own list
    fun cosmeticGroupViews(): List<CosmeticGroupView> =
        groupMeta.values.mapNotNull { meta ->
            val variants = meta.variantIds.mapNotNull { cosmeticDefinitions[it] }
            if (variants.isEmpty()) {
                null
            } else {
                CosmeticGroupView(meta.id, meta.type, meta.name, meta.allowedSlots, variants)
            }
        }

    fun groupContaining(id: Int): CosmeticGroupView? =
        cosmeticGroupViews().firstOrNull { group ->
            group.groupId == id || group.variants.any { it.id == id }
        }

    // Label to representative variant id in backend order with the slim/wide axis collapsed away
    fun userFacingVariants(group: CosmeticGroupView): List<Pair<String, Int>> {
        val byLabel = LinkedHashMap<String, Int>()
        for (variant in group.variants) {
            byLabel.getOrPut(variant.variantName) { variant.id }
        }
        return byLabel.map { it.key to it.value }
    }

    fun ownedCosmeticGroupIds(): List<Int> =
        cosmeticGroupViews()
            .filter { group -> group.variants.any { it.id in ownedCosmeticIds } }
            .map { it.groupId }

    fun resolveVariantForSkin(variantId: Int, slim: Boolean): Int {
        val definition = cosmeticDefinitions[variantId] ?: return variantId
        if (definition.model == null) return variantId
        val meta = groupMeta[definition.groupId] ?: return variantId
        val wanted = if (slim) "slim" else "wide"
        val sibling = meta.variantIds
            .asSequence()
            .mapNotNull { cosmeticDefinitions[it] }
            .firstOrNull { it.variantName == definition.variantName && it.model == wanted }
        return sibling?.id ?: variantId
    }

    fun reset() {
        cosmeticDefinitions.clear()
        emoteDefinitions.clear()
        groupMeta.clear()
        remoteEquipped.clear()
        particleColors.clear()
        goonPlusUsers.clear()
        localEquipped = EquippedCosmetics()
        selectedEmoteId = null
        ownedCosmeticIds = emptySet()
        ownedEmoteIds = emptySet()
        version++
    }

    private data class GroupMeta(
        val id: Int,
        val type: CosmeticType,
        val name: String,
        val allowedSlots: List<BodySlot>,
        val variantIds: List<Int>,
    )

    private fun CosmeticGroupResponse.toMeta(): GroupMeta =
        GroupMeta(id, type, name, allowedSlots, variants.map { it.id })
}

data class CosmeticGroupView(
    val groupId: Int,
    val type: CosmeticType,
    val name: String,
    val allowedSlots: List<BodySlot>,
    val variants: List<CosmeticDefinition>,
)
