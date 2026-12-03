package dev.microcontrollers.itemphysicliteconfig.config;

import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.annotations.Checkbox;
import org.goonclient.goonconfig.api.config.v1.annotations.Slider;

public class TheConfig extends Config {
    public static TheConfig INSTANCE = new TheConfig();

    @Checkbox(
            title = "itemphysicliteconfig.enabled",
            description = "itemphysicliteconfig.enabled.description"
    )
    public static boolean enabled = false;

    @Slider(
            title = "itemphysicliteconfig.rotate-speed",
            description = "itemphysicliteconfig.rotate-speed.description",
            max = 2F, // The official config allows up to 10x but this is crazy and I think 2x suffices
            step = 0.1F
    )
    public static float rotateSpeed = 1.0F;

    private TheConfig() {
        super("itemphysicliteconfig.mixins.json", "/assets/itemphysicliteconfig/icon.png", "ItemPhysic Lite", Category.QOL);
        save();
    }
}
