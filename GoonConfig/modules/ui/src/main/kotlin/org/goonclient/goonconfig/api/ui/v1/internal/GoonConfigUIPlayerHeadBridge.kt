package org.goonclient.goonconfig.api.ui.v1.internal

import org.goonclient.compose.render.GoonBitmap
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.InternalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.PlayerSkinLayers
import org.goonclient.goonconfig.api.ui.v1.components.PlayerSkinLayersResult
import java.util.UUID

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
@Suppress("DEPRECATION")
public interface GoonConfigUIPlayerHeadBridge {
    public val revision: Int

    public fun head(id: UUID?): GoonBitmap?

    public fun defaultHead(id: UUID): GoonBitmap?

    public fun localPlayerId(): UUID?

    public fun localPlayerName(): String?

    public fun skinTexture(id: UUID): String?

    public fun skinLayers(id: UUID): PlayerSkinLayers?

    public fun skinLayers(texture: String): PlayerSkinLayersResult
}

@ExperimentalGoonConfigUiApi
private val loadedHeadBridge: GoonConfigUIPlayerHeadBridge? by lazy {
    loadBridge(GoonConfigUIPlayerHeadBridge::class.java, "player heads fall back to a placeholder")
}

@ExperimentalGoonConfigUiApi
internal fun playerHeadBridge(): GoonConfigUIPlayerHeadBridge? = loadedHeadBridge
