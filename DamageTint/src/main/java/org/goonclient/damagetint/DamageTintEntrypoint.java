package org.goonclient.damagetint;

import net.fabricmc.api.ClientModInitializer;
import org.goonclient.damagetint.client.DamageTintClient;

public class DamageTintEntrypoint implements ClientModInitializer {

    public void onInitializeClient() {
        DamageTintClient.INSTANCE.initialize();
    }
}
