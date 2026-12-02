package org.goonclient.spice.platform.impl.fabric

import org.goonclient.spice.platform.api.Platform

class FabricPlatform : Platform {
    init {
        instance = this
    }

    override val id = Platform.ID.Fabric

    companion object {
        var instance: FabricPlatform = FabricPlatform()
    }
}
