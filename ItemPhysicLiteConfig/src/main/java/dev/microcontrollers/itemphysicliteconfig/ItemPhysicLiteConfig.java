package dev.microcontrollers.itemphysicliteconfig;

import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import dev.microcontrollers.itemphysicliteconfig.config.TheConfig;
import net.fabricmc.api.ClientModInitializer;

@Entrypoint
public class ItemPhysicLiteConfig implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TheConfig.INSTANCE.preload();
    }
}
