package org.goonclient.scrolltweaks;

import net.fabricmc.api.ModInitializer;

import org.goonclient.scrolltweaks.config.ScrollTweaksConfig;

public class ScrollTweaks
    implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static ScrollTweaksConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new ScrollTweaksConfig();
    }
}
