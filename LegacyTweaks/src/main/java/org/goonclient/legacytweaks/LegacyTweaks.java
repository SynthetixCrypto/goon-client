package org.goonclient.legacytweaks;

import net.fabricmc.api.ModInitializer;

import org.goonclient.legacytweaks.config.LegacyTweaksConfig;

public class LegacyTweaks
        implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static LegacyTweaksConfig config;

    public static boolean isRenderingItemInFirstPerson;

    @Override
    public void onInitialize(
    ) {
        config = new LegacyTweaksConfig();
    }
}
