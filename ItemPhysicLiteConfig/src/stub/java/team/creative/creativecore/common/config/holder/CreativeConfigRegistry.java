package team.creative.creativecore.common.config.holder;

import team.creative.creativecore.common.config.sync.ConfigSynchronization;

public class CreativeConfigRegistry {

    public static final CreativeConfigRegistry ROOT = new CreativeConfigRegistry();

    public ConfigHolderDynamic registerValue(String name, Object value, ConfigSynchronization sync, boolean forceSync) {
        return null;
    }
}
