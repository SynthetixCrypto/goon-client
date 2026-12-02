package org.goonclient.mountopacity;

import net.fabricmc.api.ModInitializer;

import org.goonclient.mountopacity.config.MountOpacityConfig;
import org.goonclient.mountopacity.entities.EventHelper;
import org.goonclient.goonconfig.api.event.v1.EventManager;

public class MountOpacity
    implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static MountOpacityConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new MountOpacityConfig();

        EventManager.INSTANCE.register(new EventHelper());
    }
}
