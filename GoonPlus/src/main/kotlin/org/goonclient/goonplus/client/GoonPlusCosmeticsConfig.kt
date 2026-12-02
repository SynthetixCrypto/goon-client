package org.goonclient.goonplus.client

import net.minecraft.client.Minecraft
import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.config.v1.annotations.Dropdown
import org.goonclient.goonconfig.api.config.v1.annotations.Include
import org.goonclient.goonconfig.api.config.v1.annotations.Switch
import org.goonclient.goonplus.GoonPlusConstants
import org.goonclient.goonplus.client.network.http.responses.BodySlot
import org.goonclient.goonplus.client.social.FriendsRepository
import org.goonclient.goonplus.client.utils.ClientPlatform
import java.util.UUID

object GoonPlusCosmeticsConfig : Config(
    "${GoonPlusConstants.ID}-cosmetics.json",
    "Cosmetics (GoonClient)",
    Category.OTHER,
) {
    @Transient
    private val LOGGER = LogManager.getLogger()

    @JvmStatic @Include
    var migratedFromLegacyConfig = false

    @JvmStatic
    @Switch(
        title = "Hide Head Cosmetics With Helmet",
        description = "Automatically hide hat cosmetics when a helmet is equipped to avoid clipping.",
    )
    var hideHeadCosmeticsWithHelmet = false

    @JvmStatic
    @Switch(
        title = "Hide Feet Cosmetics With Boots",
        description = "Automatically hide boots cosmetics when boots are equipped to avoid clipping.",
    )
    var hideFeetCosmeticsWithBoots = true

    @JvmStatic
    @Switch(
        title = "Force GoonPlus Capes",
        description = "Show the capes picked in the wardrobe even when another mod sets its own cape.",
    )
    var forceGoonPlusCapes = false

    @JvmStatic
    @Dropdown(
        title = "Capes",
        description = "Choose whose capes you can see.",
        options = ["Everyone", "Friends Only", "Self", "No One"],
        subcategory = "Visibility",
    )
    var capesVisibility: CosmeticVisibility = CosmeticVisibility.EVERYONE

    @JvmStatic
    @Dropdown(
        title = "Wings",
        description = "Choose whose wings you can see.",
        options = ["Everyone", "Friends Only", "Self", "No One"],
        subcategory = "Visibility",
    )
    var wingsVisibility: CosmeticVisibility = CosmeticVisibility.EVERYONE

    @JvmStatic
    @Dropdown(
        title = "Gloves",
        description = "Choose whose glove cosmetics you can see.",
        options = ["Everyone", "Friends Only", "Self", "No One"],
        subcategory = "Visibility",
    )
    var glovesVisibility: CosmeticVisibility = CosmeticVisibility.EVERYONE

    @JvmStatic
    @Dropdown(
        title = "Head",
        description = "Choose whose head cosmetics you can see.",
        options = ["Everyone", "Friends Only", "Self", "No One"],
        subcategory = "Visibility",
    )
    var hatsVisibility: CosmeticVisibility = CosmeticVisibility.EVERYONE

    @JvmStatic
    @Dropdown(
        title = "Feet",
        description = "Choose whose feet cosmetics you can see.",
        options = ["Everyone", "Friends Only", "Self", "No One"],
        subcategory = "Visibility",
    )
    var bootsVisibility: CosmeticVisibility = CosmeticVisibility.EVERYONE

    @JvmStatic
    @Dropdown(
        title = "Back",
        description = "Choose whose back cosmetics you can see.",
        options = ["Everyone", "Friends Only", "Self", "No One"],
        subcategory = "Visibility",
    )
    var backsVisibility: CosmeticVisibility = CosmeticVisibility.EVERYONE

    @JvmStatic
    @Dropdown(
        title = "Shoulders",
        description = "Choose whose shoulder cosmetics you can see.",
        options = ["Everyone", "Friends Only", "Self", "No One"],
        subcategory = "Visibility",
    )
    var shouldersVisibility: CosmeticVisibility = CosmeticVisibility.EVERYONE

    @JvmStatic
    @Dropdown(
        title = "Auras",
        description = "Choose whose auras you can see.",
        options = ["Everyone", "Friends Only", "Self", "No One"],
        subcategory = "Visibility",
    )
    var aurasVisibility: CosmeticVisibility = CosmeticVisibility.EVERYONE

    @JvmStatic
    fun isVisible(slot: BodySlot, owner: UUID): Boolean = when (visibilityFor(slot)) {
        CosmeticVisibility.EVERYONE -> true
        CosmeticVisibility.FRIENDS -> isSelf(owner) || FriendsRepository.isFriend(owner)
        CosmeticVisibility.SELF -> isSelf(owner)
        CosmeticVisibility.NOBODY -> false
    }

    private fun visibilityFor(slot: BodySlot): CosmeticVisibility = when (slot) {
        BodySlot.Cape -> capesVisibility
        BodySlot.Wings -> wingsVisibility
        BodySlot.LeftHand, BodySlot.RightHand -> glovesVisibility
        BodySlot.Hat -> hatsVisibility
        BodySlot.Boots -> bootsVisibility
        BodySlot.Backpack -> backsVisibility
        BodySlot.Shoulder -> shouldersVisibility
        BodySlot.Aura -> aurasVisibility
        BodySlot.Glasses, BodySlot.Pet, BodySlot.Unknown -> CosmeticVisibility.EVERYONE
    }

    private fun isSelf(owner: UUID): Boolean =
        owner == Minecraft.getInstance().player?.uuid ||
            runCatching { ClientPlatform.localPlayerUuid() }.getOrNull() == owner

    init {
        preload()
        migrateFromLegacyConfig()
    }

    private fun migrateFromLegacyConfig() {
        if (migratedFromLegacyConfig) return
        loadLegacyGoonPlusOptions("cosmetics", LOGGER, ::loadFrom)
        migratedFromLegacyConfig = true
        save()
    }
}
