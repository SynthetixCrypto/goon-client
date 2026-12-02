package org.goonclient.flashbacklegacy.shim.net.minecraft.world.entity.player;

import org.goonclient.flashbacklegacy.shim.net.minecraft.core.ClientAsset;

public record PlayerSkin(ClientAsset.Texture cape) {
    public static final ClientAsset.Texture HAS_CAPE = new ClientAsset.Texture() {
    };
}
