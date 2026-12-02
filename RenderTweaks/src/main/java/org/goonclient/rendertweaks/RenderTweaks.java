package org.goonclient.rendertweaks;

import net.fabricmc.api.ModInitializer;

import org.goonclient.rendertweaks.config.RenderTweaksConfig;

public class RenderTweaks
    implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static RenderTweaksConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new RenderTweaksConfig();
    }
}
