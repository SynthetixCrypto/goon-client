package org.goonclient.goonplus.client

import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.config.v1.annotations.Include
import org.goonclient.goonconfig.api.config.v1.annotations.Switch
import org.goonclient.goonplus.GoonPlusConstants

object GoonPlusScreensConfig : Config(
    "${GoonPlusConstants.ID}-screens.json",
    "Screens (GoonClient)",
    Category.OTHER,
) {
    @JvmStatic
    @Switch(
        title = "Settings",
        description = "Uses GoonClient's settings, controls and resource packs pages.",
        subcategory = "Screens",
    )
    var customSettings = false

    @JvmStatic
    @Switch(
        title = "Create and edit world",
        description = "Uses GoonClient's screens for making and editing worlds.",
        subcategory = "Screens",
    )
    var customWorlds = true

    @JvmStatic
    @Switch(
        title = "Connecting",
        description = "Uses GoonClient's screens while joining and leaving servers and worlds.",
        subcategory = "Screens",
    )
    var customConnecting = true

    @JvmStatic
    //? if > 1.8.9 {
    @Switch(
        title = "Realms",
        description = "Uses GoonClient's Realms screens.",
        subcategory = "Screens",
    )
    //?} else {
    /*@Include
    *///?}
    var customRealms = true

    @JvmStatic
    //? if = 1.8.9 {
    /*@Switch(
        title = "Modern Options layout",
        description = "Lays out the vanilla Options screen like newer versions do. Turn it off to keep it centered like 1.8.9.",
        subcategory = "Screens",
    )
    *///?} else {
    @Include
    //?}
    var modernOptionsLayout = true

    @JvmStatic @Include
    var onboardingAsked = false

    @JvmStatic @Include
    var vanillaHintShows = 0

    init {
        preload()
    }
}
