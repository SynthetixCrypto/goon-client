package org.goonclient.flashbacklegacy.shim.net.minecraft.network.protocol.configuration;

import org.goonclient.flashbacklegacy.record.LegacyPacket;
import org.goonclient.flashbacklegacy.shim.net.minecraft.network.ProtocolInfo;

public class ConfigurationProtocols {
    private static final ProtocolInfo<?> CLIENTBOUND = () -> LegacyPacket.CODEC;

    public static ProtocolInfo<?> get$CLIENTBOUND() {
        return CLIENTBOUND;
    }
}
