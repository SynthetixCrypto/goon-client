@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import net.minecraft.client.gui.screens.TitleScreen
import org.goonclient.goonconfig.api.ui.v1.ChangelogSources
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.ModCardIcons
import org.goonclient.goonconfig.api.ui.v1.ModSortModes
import org.goonclient.goonconfig.api.ui.v1.GoonConfigUI
import org.goonclient.goonconfig.api.ui.v1.components.ProvidePopupSounds
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigPage
import org.goonclient.goonconfig.api.ui.v1.page.GoonConfigPages
import org.goonclient.goonconfig.api.ui.v1.page.PageGroup
import org.goonclient.goonconfig.api.ui.v1.page.PageText
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme
import org.goonclient.goonconfig.internal.ui.screens.ModConfig
import org.goonclient.goonplus.GoonPlusConstants
import org.goonclient.goonplus.client.GoonPlusConfig
import org.goonclient.goonplus.client.features.DefaultModOrder
import org.goonclient.goonplus.client.gui.lobbyshell.LobbyPage
import org.goonclient.goonplus.client.gui.screens.settings.SettingsMemory
import org.goonclient.goonplus.client.utils.ClientPlatform

object GoonPlusGoonConfigIntegration {
    private const val MODS_PAGE = "goonconfig:mods"
    private const val BRAND_LOGO = "assets/goonplus/brand/goonclient.svg"
    private const val MOD_ICONS = "assets/goonplus/modicons/"
    private const val GOONCLIENT_GROUP_ORDER = 150

    private val modIcons = setOf(
        "betterhurtcam", "betternightvision", "betterscreens", "blur", "confirmdisconnect", "countdown", "crosshairtweaks",
        "custom-block-highlight", "droppeditemtweaks", "fastquit", "fovchanger", "freelook", "gammautils", "itemphysiclite",
        "lambdynlights", "mountopacity", "numericalenchantments", "overlaytweaks", "polydium", "rendertweaks", "sciophobia",
        "scrolltweaks", "shaketweaks", "shieldstatus", "simplenickhider", "smoothskies", "tipper", "tooltipscroll",
        "waveycapes", "zoomify",
    )

    private val wardrobePage = object : GoonConfigPage(
        "goonplus:wardrobe",
        PageText.translatable("goonplus.page.wardrobe", "Wardrobe"),
        "assets/goonplus/ico/stars.svg",
        PageGroup.PERSONALIZATION,
    ) {
        override val order: Int get() = 150

        @Composable
        override fun Content() = ProvidePopupSounds(false) { GoonPlusCosmeticsScreen() }
    }

    private val goonClientGroup = PageGroup.create(
        "goonplus:goonclient",
        PageText.translatable("goonplus.pagegroup.goonclient", "GoonClient"),
        GOONCLIENT_GROUP_ORDER,
    )

    private val sectionShown by lazy { mutableStateOf(GoonPlusConfig.goonConfigSection) }

    fun showSection(shown: Boolean) {
        sectionShown.value = shown
    }

    private class GoonClientPageSpec(val slug: String, val file: String, val title: String, val icon: String)

    private class GoonClientConfigPage(spec: GoonClientPageSpec, override val order: Int, group: PageGroup) : GoonConfigPage(
        "goonplus:goonclient/${spec.slug}",
        PageText.translatable("goonplus.page.goonclient.${spec.slug}", spec.title),
        spec.icon,
        group,
    ) {
        private val configId = "${GoonPlusConstants.ID}${spec.file}.json"

        override val showInSidebar: Boolean get() = sectionShown.value

        @Composable
        override fun Content() = ModConfig(configId)
    }

    private val goonClientPages: List<GoonConfigPage> = listOf(
        GoonClientPageSpec("general", "", "General", "settings"),
        GoonClientPageSpec("cosmetics", "-cosmetics", "Cosmetics", "assets/goonplus/ico/stars.svg"),
        GoonClientPageSpec("lobby", "-lobby", "Lobby", SOCIAL_ASSETS + "minecraft-block.svg"),
        GoonClientPageSpec("mainmenu", "-mainmenu", "Main menu", "layers"),
        GoonClientPageSpec("party", "-party", "Party", SOCIAL_ASSETS + "users-01.svg"),
        GoonClientPageSpec("pause", "-pause", "Pause screen", SOCIAL_ASSETS + "pause-circle.svg"),
        GoonClientPageSpec("screens", "-screens", "Screens", "cog"),
    ).mapIndexed { index, spec -> GoonClientConfigPage(spec, index, goonClientGroup) }

    private val generalPage = goonClientPages.first()
    private val screensPage = goonClientPages.last()

    fun register() {
        if (GoonConfigPages.byId(wardrobePage.id) == null) GoonConfigPages.register(wardrobePage)
        goonClientPages.forEach { GoonConfigPages.registerIfAbsent(it) }
        ModCardIcons.register { modId, defaultIcon -> modCardIcon(modId, defaultIcon) }
        ModSortModes.register(DefaultModOrder.recommendedMode)
        ChangelogSources.register(ModpackChangelog)
        GoonConfigTheme.overrideLogo(BRAND_LOGO)
    }

    @JvmStatic
    fun openCosmetics() = GoonConfigUI.open(wardrobePage)

    fun openCosmeticsFromKeybind() {
        val screen = ClientPlatform.currentScreen()
        if (screen is GoonPlusLobbyScreen) {
            screen.showPage(LobbyPage.Wardrobe)
        } else if (screen == null || screen is TitleScreen || MainMenuReplacement.isMenu(screen)) {
            openCosmetics()
        }
    }

    @JvmStatic
    fun openMods() = GoonConfigUI.open(MODS_PAGE)

    @JvmStatic
    fun openSettings() = GoonConfigUI.open()

    @JvmStatic
    fun openGoonClientSettings() = openReturning { GoonConfigUI.open(generalPage) }

    @JvmStatic
    fun openScreensSettings() = openReturning { GoonConfigUI.open(screensPage) }

    fun openSettingsReturning() = openReturning { GoonConfigUI.open() }

    private fun openReturning(open: () -> Unit) {
        val host = ClientPlatform.currentScreen()?.takeUnless { GoonConfigUI.isGoonConfigScreen(it) }
        SettingsMemory.openReturningTo(host, open)
    }

    private fun modCardIcon(modId: String, defaultIcon: String?): String? {
        val id = when (val base = modId.replaceFirst(Regex("(v\\d+)?\\.(json|toml)$"), "")) {
            "fullbright", "goonfullbright" -> "gammautils"
            "legacy_waveycapes" -> "waveycapes"
            "tntcountdown" -> "countdown"
            "itemphysicliteconfig.mixins", "oitemphysic" -> "itemphysiclite"
            "hypixelautotip" -> "tipper"
            else -> base
        }
        if (id.startsWith("goonplus")) return MOD_ICONS + "goonplus.svg"
        return if (id in modIcons) "$MOD_ICONS$id.svg" else defaultIcon
    }
}
