package dev.microcontrollers.overlaytweaks.config;

import org.goonclient.compose.render.GoonColor;
import net.minecraft.client.resources.language.I18n;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.Tree;
import org.goonclient.goonconfig.api.config.v1.ValueFormatter;
import org.goonclient.goonconfig.api.config.v1.annotations.*;

import java.lang.Number;

public class OverlayTweaksConfig extends Config {
    public static OverlayTweaksConfig INSTANCE = new OverlayTweaksConfig();

    @MasterToggle
    public static boolean enabled = true;

    @Switch(
            title = "overlay-tweaks.remove-fire-overlay-when-resistant",
            description = "overlay-tweaks.remove-fire-overlay-when-resistant.description",
            category = "overlay-tweaks.hud",
            subcategory = "overlay-tweaks.fire"
    )
    public static boolean removeFireOverlay = false;

    @Slider(
            title = "overlay-tweaks.fire-overlay-height",
            description = "overlay-tweaks.fire-overlay-height.description",
            category = "overlay-tweaks.hud",
            subcategory = "overlay-tweaks.fire",
            min = -0.5F,
            max = 0F,
            step = 0.01F
    )
    public static float fireOverlayHeight = 0F;

    @Slider(
            title = "overlay-tweaks.fire-overlay-opacity",
            description = "overlay-tweaks.fire-overlay-opacity.description",
            category = "overlay-tweaks.hud",
            subcategory = "overlay-tweaks.fire",
            formatter = FireOpacityFormatter.class
    )
    public static float fireOverlayOpacity = 90F;

    @Include // for backwards compat
    public static float customFireOverlayOpacity = -1F;

    @Switch(
            title = "overlay-tweaks.remove-water-overlay",
            description = "overlay-tweaks.remove-water-overlay.description",
            category = "overlay-tweaks.hud",
            subcategory = "overlay-tweaks.liquid"
    )
    public static boolean removeWaterOverlay = false;

    @Slider(
            title = "overlay-tweaks.freezing-overlay-opacity",
            description = "overlay-tweaks.freezing-overlay-opacity.description",
            category = "overlay-tweaks.hud",
            subcategory = "overlay-tweaks.environmental",
            formatter = Percentage.class
    )
    public static float freezingOpacity = 100F;

    @Slider(
            title = "overlay-tweaks.suffocation-overlay-brightness",
            description = "overlay-tweaks.suffocation-overlay-brightness.description",
            category = "overlay-tweaks.hud",
            subcategory = "overlay-tweaks.environmental",
            formatter = Percentage.class
    )
    public static float suffocationOverlayBrightness = 10F;

    @Slider(
            title = "overlay-tweaks.nether-portal-opacity",
            description = "overlay-tweaks.nether-portal-opacity.description",
            category = "overlay-tweaks.hud",
            subcategory = "overlay-tweaks.environmental",
            formatter = Percentage.class
    )
    public static float netherPortalOpacity = 100F;

    @Slider(
            title = "overlay-tweaks.shield-height",
            description = "overlay-tweaks.shield-height.description",
            category = "overlay-tweaks.items",
            subcategory = "overlay-tweaks.shields",
            min = -0.5F,
            max = 0F,
            step = 0.01F
    )
    public static float customShieldHeight = 0F;

    @Color(
            title = "overlay-tweaks.item-cooldown-color",
            description = "overlay-tweaks.item-cooldown-color.description",
            category = "overlay-tweaks.items",
            subcategory = "overlay-tweaks.cooldown"
    )
    public static GoonColor itemCooldownColor = new GoonColor(0x7FFFFFFF);

    @Slider(
            title = "overlay-tweaks.equippable-overlay-opacity",
            description = "overlay-tweaks.equippable-overlay-opacity.description",
            category = "overlay-tweaks.items",
            subcategory = "overlay-tweaks.equippables",
            formatter = Percentage.class
    )
    public static float equipableOpacity = 100F;

    @Slider(
            title = "overlay-tweaks.spyglass-overlay-opacity",
            description = "overlay-tweaks.spyglass-overlay-opacity.description",
            category = "overlay-tweaks.items",
            subcategory = "overlay-tweaks.spyglass",
            formatter = Percentage.class
    )
    public static float spyglassOpacity = 100F;

    @Color(
            title = "overlay-tweaks.spyglass-background-color",
            description = "overlay-tweaks.spyglass-background-color.description",
            category = "overlay-tweaks.items",
            subcategory = "overlay-tweaks.spyglass"
    )
    public static GoonColor spyglassColor = new GoonColor(0xFF000000);

    @Switch(
            title = "overlay-tweaks.keep-hand-in-hidden-hud",
            description = "overlay-tweaks.keep-hand-in-hidden-hud.description",
            category = "overlay-tweaks.miscellaneous",
            subcategory = "overlay-tweaks.hand"
    )
    public static boolean keepHand = false;

    @Slider(
            title = "overlay-tweaks.hand-invisibility-opacity",
            description = "overlay-tweaks.hand-invisibility-opacity.description",
            category = "overlay-tweaks.miscellaneous",
            subcategory = "overlay-tweaks.hand",
            formatter = Percentage.class
    )
    public static float handInvisibilityOpacity = 0F;

    @Slider(
            title = "overlay-tweaks.elder-guardian-opacity",
            description = "overlay-tweaks.elder-guardian-opacity.description",
            category = "overlay-tweaks.miscellaneous",
            subcategory = "overlay-tweaks.elder-guardian",
            formatter = Percentage.class
    )
    public static float elderGuardianOpacity = 100F;

    @Slider(
            title = "overlay-tweaks.elder-guardian-scale",
            description = "overlay-tweaks.elder-guardian-scale.description",
            category = "overlay-tweaks.miscellaneous",
            subcategory = "overlay-tweaks.elder-guardian",
            min = 0.1F,
            max = 2F,
            step = 0.1F,
            formatter = Percentage.class
    )
    public static float elderGuardianScale = 1F;

    private OverlayTweaksConfig() {
        super("overlaytweaks.json", "/assets/overlaytweaks/icon.png", "Overlay Tweaks", Category.QOL);
        save();
    }

    @Override
    protected void onInitialized(Tree tree) {
        if (customFireOverlayOpacity < 0F) return;
        getProperty("fireOverlayOpacity").setAs(customFireOverlayOpacity == 100F ? 90F : customFireOverlayOpacity);
        getProperty("customFireOverlayOpacity").setAs(-1F);
        save();
    }

    public static final class FireOpacityFormatter implements ValueFormatter {
        @Override
        public String format(Number value) {
            int percent = Math.round(value.floatValue());
            return percent == (int) 90F ? I18n.get("overlay-tweaks.vanilla") : String.valueOf(percent);
        }
    }

    public static final class Percentage implements ValueFormatter {
        @Override
        public String format(Number value) {
            return value + "%";
        }
    }
}
