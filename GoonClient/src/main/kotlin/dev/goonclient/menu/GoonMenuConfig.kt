package dev.goonclient.menu

import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.config.v1.annotations.Switch

object GoonMenuConfig : Config(
    "goonmenu.json",
    "Goon Client",
    Category.OTHER,
) {
    @JvmStatic
    @Switch(
        title = "Vanilla Main Menu",
        description = "Use the vanilla Minecraft title screen instead of the Goon Client main menu.",
    )
    var useVanillaMainMenu = false
}
