package org.goonclient.overlaytweaks;

import net.fabricmc.api.ModInitializer;

import org.goonclient.overlaytweaks.config.OverlayTweaksConfig;

public class OverlayTweaks
    implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static OverlayTweaksConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new OverlayTweaksConfig();
    }
}
