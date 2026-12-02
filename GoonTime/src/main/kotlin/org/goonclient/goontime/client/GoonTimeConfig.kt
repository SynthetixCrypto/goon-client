package org.goonclient.goontime.client

import com.mojang.blaze3d.platform.InputConstants
import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.config.v1.Property
import org.goonclient.goonconfig.api.config.v1.annotations.Checkbox
import org.goonclient.goonconfig.api.config.v1.annotations.Dropdown
import org.goonclient.goonconfig.api.config.v1.annotations.Keybind
import org.goonclient.goonconfig.api.config.v1.annotations.Slider
import org.goonclient.goonconfig.api.config.v1.annotations.Switch
import org.goonclient.goonconfig.api.event.v1.eventHandler
import org.goonclient.goonconfig.api.event.v1.events.TickEvent
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindHelper
import org.goonclient.goontime.GoonTimeConstants
import org.goonclient.goontime.client.realtime.RealTimeHandler
import java.util.function.Consumer

object GoonTimeConfig : Config("${GoonTimeConstants.ID}.json", "/assets/goontime/goontime_dark.svg", GoonTimeConstants.NAME, Category.QOL) {
    // TODO
    // @Info(
    //     text = "Credits to Fyu for the original TimeChanger mod.",
    //     type = InfoType.INFO,
    //     size = 2,
    //     category = "Time"
    // )
    // private var credits = false

    @Switch(
        title = "Enabled",
    ) @JvmStatic var isEnabled = false

    @Checkbox(
        title = "Use IRL time",
    ) @JvmStatic
    var isIrlTime = false

    @Checkbox(
        title = "Use IRL lunar phase",
    ) @JvmStatic
    var irlLunarPhases = false

    @Dropdown(
        title = "Moon phase",
        options = ["Default", "Full Moon", "Waning Gibbous", "Last Quarter", "Waning Crescent", "New Moon", "Waxing Crescent", "First Quarter", "Waxing Gibbous"],
    )
    var moonPhase = 0

    @JvmStatic
    val moonPhaseOverride: Int
        get() = if (irlLunarPhases) RealTimeHandler.currentLunarPhase else moonPhase - 1

    @Slider(
        title = "Time",
        min = 0f, max = 24f, step = 0.5f
    )
    var time = 12f

    @Checkbox(
        title = "Fast Time",
    )
    var fastTime = false

    @Slider(
        title = "Speed",
        min = 0.1f, max = 100f, step = 0.1f
    )
    var fastSpeed = 10f

    @Keybind(
        title = "Forward Key Bind",
        description = "Moves time forwards while held.",
    )
    var forwardKeyBind = KeybindHelper.builder().key(InputConstants.KEY_RBRACKET).action(Consumer<Boolean> { timeDirection += if (it) 1 else -1 }).register()

    @Keybind(
        title = "Backward Key Bind",
        description = "Moves time backwards while held.",
    )
    var backwardKeybind = KeybindHelper.builder().key(InputConstants.KEY_LBRACKET).action(Consumer<Boolean> { timeDirection -= if (it) 1 else -1 }).register()

    @Slider(
        title = "Key Bind Speed",
        description = "In-game hours per second while a key bind is held.",
        min = 0.1f, max = 12f, step = 0.1f
    )
    var keybindSpeed = 1f

    private var timeDirection = 0

    init {
        eventHandler { _: TickEvent.End ->
            if (timeDirection != 0) time = (time + timeDirection * keybindSpeed / 20f).coerceIn(0f, 24f)
        }

        addDependency("moonPhase", "IRL Lunar Phase") { if (irlLunarPhases) Property.Display.DISABLED else Property.Display.SHOWN }

        addDependency("time", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("time", "Fast Time") { if (fastTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("fastTime", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("fastSpeed", "fastTime")

        addDependency("forwardKeyBind", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("backwardKeybind", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }
        addDependency("keybindSpeed", "IRL Time") { if (isIrlTime) Property.Display.DISABLED else Property.Display.SHOWN }

        addCallback<Boolean>("isIrlTime") { enabled ->
            if (enabled) RealTimeHandler.populateTime()
            false
        }
    }
}
