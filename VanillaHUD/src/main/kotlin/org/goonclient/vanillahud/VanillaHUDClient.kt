package org.goonclient.vanillahud

import net.fabricmc.api.ClientModInitializer
//? if > 1.8.9 {
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
//?} else {
/*import org.goonclient.goonconfig.api.event.v1.events.InitializationEvent
import org.goonclient.goonconfig.api.event.v1.events.TickEvent
import org.goonclient.goonconfig.api.event.v1.invoke.EventHandler
*///?}
import org.goonclient.goonconfig.api.event.v1.EventManager
import org.goonclient.goonconfig.api.event.v1.events.WorldEvent
import java.util.function.Consumer
import org.goonclient.goonconfig.api.hud.v1.HudGroups
import org.goonclient.goonconfig.api.hud.v1.HudManager
import org.goonclient.vanillahud.compat.HudElementCompat
import org.goonclient.vanillahud.hud.AirHud
import org.goonclient.vanillahud.hud.ArmorHud
import org.goonclient.vanillahud.hud.ExperienceBarHud
import org.goonclient.vanillahud.hud.ExperienceLevelHud
import org.goonclient.vanillahud.hud.HealthHud
import org.goonclient.vanillahud.hud.HotbarHud
import org.goonclient.vanillahud.hud.Huds
import org.goonclient.vanillahud.hud.HungerHud
import org.goonclient.vanillahud.hud.SubtitleHud
import org.goonclient.vanillahud.hud.TitleHud
import org.goonclient.vanillahud.hud.VanillaHud
import org.goonclient.vanillahud.render.HudCapture
import org.goonclient.vanillahud.util.ForceDefaultPosition
import org.goonclient.vanillahud.util.HudConfigMigrator

object VanillaHUDClient : ClientModInitializer {
    override fun onInitializeClient() {
        // before GoonConfig loads the HUDs, or it saves what it read back over the migrated files
        HudConfigMigrator.migrate()

        //? if = 1.8.9 {
        /*// 1.8.9 runs entrypoints before Minecraft.init, so the HUDs cannot be built yet: the font
        // and the language files they measure against do not exist. Defer to the end of init, at
        // the lowest priority so GoonConfig's own setup has already run.
        object : EventHandler<InitializationEvent>() {
            override fun handle(event: InitializationEvent): Boolean {
                setup()
                return true
            }

            override fun getEventClass(): Class<InitializationEvent> = InitializationEvent::class.java

            override fun getPriority(): Int = Int.MIN_VALUE
        }.register()
        *///?} else
        setup()
    }

    private fun setup() {
        Huds.all.forEach {
            HudManager.register(it, "vanillahud", "/assets/vanillahud/vanillahud_dark.svg")
        }

        HudGroups.registerDefault(
            "vanillahud-hotbar", "Hotbar",
            HotbarHud::class.java, HealthHud::class.java, ArmorHud::class.java, HungerHud::class.java, AirHud::class.java,
            ExperienceBarHud::class.java, ExperienceLevelHud::class.java,
        )
        HudGroups.registerDefault("vanillahud-title", "Title & Subtitle", TitleHud::class.java, SubtitleHud::class.java)

        //? if > 1.8.9 {
        ClientTickEvents.END_CLIENT_TICK.register(ClientTickEvents.EndTick { onTick() })
        //?} else {
        /*// same per tick refresh the newer versions get from the Fabric end tick event: without it
        // the editor previews keep whatever they measured when the editor opened
        EventManager.register(TickEvent.End::class.java, Consumer { onTick() })
        *///?}

        // close every icon, or animated ones keep the atlas redrawing even after the world unloads
        EventManager.register(WorldEvent.Unload::class.java, Consumer { HudCapture.closeIcons() })

        HudElementCompat.init()
    }

    private fun onTick() {
        ForceDefaultPosition.tick()
        VanillaHud.markRefreshDue()
        if (HudManager.isEditing) VanillaHud.refreshAll()
    }
}
