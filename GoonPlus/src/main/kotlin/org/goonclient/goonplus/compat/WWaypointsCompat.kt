package org.goonclient.goonplus.compat

//? if wwaypoints {
import net.fabricmc.loader.api.FabricLoader
import org.goonclient.goonconfig.api.event.v1.eventHandler
import org.goonclient.goonconfig.api.event.v1.events.TickEvent
import org.goonclient.goonplus.client.utils.ServerUtils
import org.goonclient.goonplus.mixin.compat.wwaypoints.ServerFeaturePolicyInvoker

object WWaypointsCompat {
    // cached once a tick since wWaypoints checks its policy several times a frame
    @JvmStatic
    @Volatile
    var isOnHypixel = false
        private set

    fun initialize() {
        if (!Mods.wwaypoints) return
        eventHandler { _: TickEvent.End ->
            val onHypixel = ServerUtils.isOnHypixel()
            if (onHypixel == isOnHypixel) return@eventHandler
            isOnHypixel = onHypixel
            // wWaypoints only tells its listeners (like GoonConfig's greyed out rows) about policy changes the server sends
            ServerFeaturePolicyInvoker.`goonplus$notifyListeners`()
        }
    }
}
//?}
