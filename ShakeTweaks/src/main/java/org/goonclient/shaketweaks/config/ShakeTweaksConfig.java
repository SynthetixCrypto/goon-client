package org.goonclient.shaketweaks.config;

import org.goonclient.shaketweaks.ShakeTweaks;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.annotations.Switch;

public class ShakeTweaksConfig extends Config {
    public ShakeTweaksConfig() {
        super(ShakeTweaks.ID + ".json", ShakeTweaks.NAME, Category.QOL);

        loadFrom("patcher.toml");
    }

    @Switch(
        title = "Remove Screen Bobbing",
        description = "While using View Bobbing, only remove the view aspect but have the hand still bounce around."
    )
    public boolean removeViewBobbing;

    @Switch(
        title = "Remove Map Bobbing",
        description = "While using View Bobbing, remove the hand bobbing when holding a map."
    )
    public boolean mapBobbing;
}
