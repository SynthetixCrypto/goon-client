package org.goonclient.autotext.client

import org.goonclient.goonconfig.api.commands.v1.CommandManager
import org.goonclient.goonconfig.api.config.v1.ConfigManager
import org.goonclient.goonconfig.api.event.v1.eventHandler
import org.goonclient.goonconfig.api.event.v1.events.ServerJoinEvent
import org.goonclient.goonconfig.api.event.v1.events.TickEvent
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.SettingRowDecorators

object AutoTextClient {
    private var initialized = false

    fun initialize() {
        if (initialized) return
        initialized = true
        AutoTextConfig.preload()
        @OptIn(ExperimentalGoonConfigUiApi::class)
        SettingRowDecorators.register(MacroList)
        MacroEditorTree.syncRegistry()
        ConfigManager.addProfileChangeListener { AutoTextRuntime.onProfileChanged() }
        AutoTextRuntime.initialize()

        eventHandler { _: TickEvent.Start -> AutoTextRuntime.beginTick() }
        eventHandler { _: TickEvent.End ->
            AutoTextRuntime.syncIfChanged()
            MacroEditorTree.syncRegistry()
        }
        eventHandler { _: ServerJoinEvent -> AutoTextRuntime.clearSession() }

        CommandManager.register(CommandManager.literal("autotext").executes {
            MacroEditorTree.open()
            1
        })
    }
}
