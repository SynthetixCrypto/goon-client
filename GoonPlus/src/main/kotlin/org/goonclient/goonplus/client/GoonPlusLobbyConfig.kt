package org.goonclient.goonplus.client

import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.config.v1.annotations.Dropdown
import org.goonclient.goonconfig.api.config.v1.annotations.Include
import org.goonclient.goonconfig.api.config.v1.annotations.Slider
import org.goonclient.goonconfig.api.config.v1.annotations.Switch
import org.goonclient.goonconfig.internal.GoonConfigConfig
import org.goonclient.goonplus.GoonPlusConstants
import org.goonclient.goonplus.client.gui.widgets.WidgetMigration
import org.goonclient.goonplus.client.lobby.LobbyCaptureFrequency
import org.goonclient.goonplus.client.lobby.LobbyCaptureView
import org.goonclient.goonplus.client.lobby.LobbyMusic
import org.goonclient.goonplus.client.lobby.LobbyReveal
import org.goonclient.goonplus.client.lobby.LobbySceneStore
import org.goonclient.goonplus.client.lobby.LobbyTime
import org.goonclient.goonplus.compat.Mods
import org.goonclient.goonplus.compat.SparkCompat
import kotlin.math.roundToInt

object GoonPlusLobbyConfig : Config(
    "${GoonPlusConstants.ID}-lobby.json",
    "Lobby (GoonClient)",
    Category.OTHER,
) {
    @Transient
    private val LOGGER = LogManager.getLogger()

    @JvmStatic @Include
    var migratedFromSplitConfigs = false

    @JvmStatic @Include
    var serverListView = false

    @JvmStatic @Include
    var tourSeen = false

    @JvmStatic
    @Dropdown(
        title = "Lobby Reveal",
        description = "Choose how the lobby scene appears when the menu opens.",
        options = ["Random", "Wave", "Focus pull", "First light"],
    )
    var lobbyReveal: LobbyReveal = LobbyReveal.RANDOM

    @JvmStatic
    @Dropdown(
        title = "Lobby Time",
        description = "Choose the time of day in the lobby scene.",
        options = ["As captured", "Match theme", "Real time", "Day", "Sunset", "Night"],
    )
    var lobbyTime: LobbyTime = LobbyTime.CAPTURED

    @JvmStatic
    @Switch(
        title = "Vignette",
        description = "Darken the edges of the lobby background.",
    )
    var lobbyVignette = true

    @JvmStatic
    @Dropdown(
        title = "Lobby Music",
        description = "Choose the music that plays in the lobby.",
        options = ["Match scene", "Day", "Night", "Sunset", "Aurora", "Home", "Cave", "Nether", "The End", "Minecraft music", "Off"],
    )
    var lobbyMusic: LobbyMusic = LobbyMusic.MATCH_SCENE

    @JvmStatic
    @Slider(
        title = "Lobby Music Volume",
        description = "How loud the lobby music plays, in percent.",
        min = 0f,
        max = 100f,
        step = 5f,
    )
    var lobbyMusicVolume = 100f

    @JvmStatic @Include
    var lobbyMusicVolumeInherited = false

    @JvmStatic
    @Switch(
        title = "Mute Lobby Music",
        description = "Silence the lobby music and GoonConfig's ambience without changing your track or volume.",
    )
    var lobbyMusicMuted = false

    @JvmStatic
    @Switch(
        title = "Mute When Unfocused",
        description = "Fade out the lobby music while the game window isn't focused.",
    )
    var muteLobbyMusicUnfocused = false

    @JvmStatic
    @Switch(
        title = "Mute During Media",
        description = "Fade out the lobby music and GoonConfig's ambience while music or a video plays on your computer.",
    )
    var muteAmbienceDuringMedia = true

    @JvmStatic
    @Switch(
        title = "Quit Without Asking",
        description = "Close the game as soon as you press the X button in the lobby, without asking first.",
        subcategory = "Quit Button",
    )
    var quitWithoutConfirmation = false

    @JvmStatic
    @Switch(
        title = "Click Twice to Quit",
        description = "Press the X button twice to close the game, with no popup.",
        subcategory = "Quit Button",
    )
    var quitClickTwice = false

    @JvmStatic @Include
    var lobbyMediaWidget = true

    @JvmStatic @Include
    var lobbyMediaWidgetSize: LobbyMediaSize = LobbyMediaSize.COMPACT

    @JvmStatic @Include
    var lobbyWidgets = ""

    @JvmStatic @Include
    var lobbyWidgetOrder = ""

    @JvmStatic @Include
    var widgetsMigrated = false

    @JvmStatic
    @Dropdown(
        title = "Scene Capture",
        description = "How often the lobby saves scenes while you play. You can still capture a spot by hand.",
        options = ["Often", "Normal", "Rarely", "Off"],
    )
    var lobbyCaptureFrequency: LobbyCaptureFrequency = LobbyCaptureFrequency.NORMAL

    @JvmStatic
    @Dropdown(
        title = "Scene View",
        description = "Use the best view around you, or a random good one.",
        options = ["Best", "Random"],
    )
    var lobbyCaptureView: LobbyCaptureView = LobbyCaptureView.BEST

    @JvmStatic
    @Slider(
        title = "Automatic Scene Limit",
        description = "How many automatic captures to keep. 0 keeps them all. Favourites are never removed.",
        min = 0f,
        max = 100f,
        step = 5f,
    )
    var sceneCaptureLimit = 0f

    init {
        preload()
        migrateFromSplitConfigs()
        migrateWidgets()
        LobbySceneStore.captureLimit = sceneCaptureLimit.roundToInt()
        addCallback("sceneCaptureLimit") { LobbySceneStore.captureLimit = sceneCaptureLimit.roundToInt() }
        hideIf("lobbyMusicVolume") { lobbyMusic == LobbyMusic.OFF || lobbyMusic == LobbyMusic.MINECRAFT }
        hideIf("muteLobbyMusicUnfocused") { lobbyMusic == LobbyMusic.OFF || lobbyMusic == LobbyMusic.MINECRAFT }
        hideIf("quitClickTwice") { quitWithoutConfirmation }
        hideIf("muteAmbienceDuringMedia") { !Mods.evergreenHud }
        inheritMusicVolume()
    }

    fun inheritMusicVolume() {
        if (lobbyMusicVolumeInherited || GoonConfigConfig.INSTANCE?.getTree() == null) return
        lobbyMusicVolume = if (GoonConfigConfig.enableUIAmbience) GoonConfigConfig.uiAmbienceVolume.coerceIn(0f, 100f) else 0f
        lobbyMusicVolumeInherited = true
        save()
    }

    private fun migrateFromSplitConfigs() {
        if (migratedFromSplitConfigs) return
        loadGoonPlusOptions("${GoonPlusConstants.ID}.json", "lobby", LOGGER, ::loadFrom)
        loadGoonPlusOptions("${GoonPlusConstants.ID}-mainmenu.json", "lobby", LOGGER, ::loadFrom)
        migratedFromSplitConfigs = true
        save()
    }

    private fun migrateWidgets() {
        if (widgetsMigrated) return
        lobbyWidgets = WidgetMigration.lobby(lobbyWidgets, lobbyMediaWidget, SparkCompat.installed)
        widgetsMigrated = true
        save()
    }
}

enum class LobbyMediaSize(private val label: String) {
    COMPACT("Compact"),
    LARGE("Large");

    override fun toString(): String = label
}
