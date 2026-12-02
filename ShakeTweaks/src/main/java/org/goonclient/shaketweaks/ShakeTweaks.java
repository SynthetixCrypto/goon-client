package org.goonclient.shaketweaks;

import net.fabricmc.api.ModInitializer;

import org.goonclient.shaketweaks.config.ShakeTweaksConfig;

public class ShakeTweaks
    implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static ShakeTweaksConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new ShakeTweaksConfig();
    }
}
