package org.goonclient.goonconfig.internal.ui.api

/**
 * Which cards are Goon Client's own modules, as opposed to other mods' settings, so the menu can list them apart
 *
 * Card ids are config file names ("chatting.json", "huds/vanillahud-title.json"), so the mod id is what is left after
 * the folder, the extension and any "-part" suffix
 */
object ClientModules {
    /** The mods built and shipped as part of Goon Client */
    private val ids = setOf(
        "goonconfig",
        "goonmenu",
        "goonplus",
        "goonblur",
        "gooncrosshair",
        "goonfullbright",
        "goonhitbox",
        "goonnametag",
        "goonreflex",
        "goontime",
        "goonweather",
        "goonzoom",
        "autotext",
        "behindyouv3",
        "chatting",
        "chattweaks",
        "colorsaturation",
        "crashpatch",
        "damagetint",
        "evergreenhud",
        "overflowanimations",
        "overflowparticles",
        "redaction",
        "soundtweaks",
        "vanillahud",
    )

    fun isClientModule(id: String?): Boolean = modId(id) != null

    /** The Goon Client mod a card id belongs to, or null when it is not one of ours */
    fun modId(id: String?): String? {
        if (id.isNullOrBlank()) return null
        val base = id.substringAfterLast('/').substringBeforeLast(".json").substringBeforeLast(".toml").lowercase()
        return sequenceOf(base, base.substringBefore('-'), base.substringBefore('.')).firstOrNull { it in ids }
    }
}
