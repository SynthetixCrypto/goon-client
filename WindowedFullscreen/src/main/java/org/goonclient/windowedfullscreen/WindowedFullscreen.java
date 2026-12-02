package org.goonclient.windowedfullscreen;

import net.fabricmc.api.ModInitializer;

import org.goonclient.windowedfullscreen.config.WindowedFullscreenConfig;
import org.goonclient.windowedfullscreen.hooks.FullscreenHook;
import org.goonclient.goonconfig.api.event.v1.EventManager;

public class WindowedFullscreen
        implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static WindowedFullscreenConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new WindowedFullscreenConfig();
        EventManager.INSTANCE.register(FullscreenHook.INSTANCE);
    }
}