package org.goonclient.droppeditemtweaks;

import net.fabricmc.api.ModInitializer;

import org.goonclient.droppeditemtweaks.config.DroppedItemTweaksConfig;

public class DroppedItemTweaks
    implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static DroppedItemTweaksConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new DroppedItemTweaksConfig();
    }
}
