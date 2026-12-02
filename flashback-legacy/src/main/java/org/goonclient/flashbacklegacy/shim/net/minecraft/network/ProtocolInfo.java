package org.goonclient.flashbacklegacy.shim.net.minecraft.network;

import org.goonclient.flashbacklegacy.shim.net.minecraft.network.codec.StreamCodec;

public interface ProtocolInfo<T> {
    StreamCodec<?, ?> codec();

    interface DetailsProvider {
    }
}
