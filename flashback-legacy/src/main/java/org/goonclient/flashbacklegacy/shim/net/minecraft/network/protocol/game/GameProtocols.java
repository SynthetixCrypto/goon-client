package org.goonclient.flashbacklegacy.shim.net.minecraft.network.protocol.game;

import org.goonclient.flashbacklegacy.record.LegacyPacket;
import org.goonclient.flashbacklegacy.shim.net.minecraft.network.protocol.SimpleUnboundProtocol;

public class GameProtocols {
    private static final SimpleUnboundProtocol<?, ?> CLIENTBOUND_TEMPLATE = decorator -> () -> LegacyPacket.CODEC;

    public static SimpleUnboundProtocol<?, ?> get$CLIENTBOUND_TEMPLATE() {
        return CLIENTBOUND_TEMPLATE;
    }
}
