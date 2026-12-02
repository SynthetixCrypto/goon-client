package dev.microcontrollers.confirmdisconnect;

import net.fabricmc.api.ClientModInitializer;

public class ConfirmDisconnect
        implements ClientModInitializer
{
    @Override
    public void onInitializeClient() {
        ConfirmDisconnectConfig.INSTANCE.preload();
    }

}
