package dev.microcontrollers.rendertweaks.config;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import org.goonclient.compose.render.GoonColor;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.annotations.*;

public class RenderTweaksConfig extends Config {
    public static final RenderTweaksConfig INSTANCE = new RenderTweaksConfig();

    @MasterToggle
    public static boolean enabled = true;

    @Switch(
            title = "rendertweaks.disable",
            description = "rendertweaks.lightning-bolt.disable.description",
            category = "rendertweaks.lightning-bolt",
            subcategory = "rendertweaks.lightning-bolt"
    )
    public static boolean disableLightning = false;

    @Color(
            title = "rendertweaks.color",
            description = "rendertweaks.lightning-bolt.color.description",
            category = "rendertweaks.lightning-bolt",
            subcategory = "rendertweaks.lightning-bolt"
    )
    public static GoonColor lightningColor = new GoonColor(ARGB.colorFromFloat(0.45F, 0.45F, 0.5F, 0.3F));

    @Switch(
            title = "rendertweaks.disable",
            description = "rendertweaks.fishing-line.disable.description",
            category = "rendertweaks.fishing-rod",
            subcategory = "rendertweaks.fishing-line"
    )
    public static boolean disableFishingLine = false;

    @Slider(
            title = "rendertweaks.fishing-line.width-multiplier",
            description = "rendertweaks.fishing-line.width-multiplier.description",
            category = "rendertweaks.fishing-rod",
            subcategory = "rendertweaks.fishing-line",
            min = 0.1F,
            max = 5.0F,
            step = 0.1F
    )
    public static float fishingLineWidthMultiplier = 1.0F;

    @Color(
            title = "rendertweaks.color",
            description = "rendertweaks.fishing-line.color.description",
            category = "rendertweaks.fishing-rod",
            subcategory = "rendertweaks.fishing-line"
    )
    public static GoonColor fishingLineColor = new GoonColor(-16777216);

    @Switch(
            title = "rendertweaks.disable",
            description = "rendertweaks.fishing-bobber.disable.description",
            category = "rendertweaks.fishing-rod",
            subcategory = "rendertweaks.fishing-bobber"
    )
    public static boolean disableFishingBobber = false;

    @Color(
            title = "rendertweaks.color",
            description = "rendertweaks.fishing-bobber.color.description",
            category = "rendertweaks.fishing-rod",
            subcategory = "rendertweaks.fishing-bobber"
    )
    public static GoonColor fishingBobberColor = new GoonColor(-1);

    @Switch(
            title = "rendertweaks.fishing-bobber.hide-hooked-on-self",
            description = "rendertweaks.fishing-bobber.hide-hooked-on-self.description",
            category = "rendertweaks.fishing-rod",
            subcategory = "rendertweaks.fishing-bobber"
    )
    public static boolean hideBobberHookedOnSelf = false;

    @Switch(
            title = "rendertweaks.disable",
            description = "rendertweaks.world-border.stationary.disable.description",
            category = "rendertweaks.world-border",
            subcategory = "rendertweaks.world-border.stationary"
    )
    public static boolean disableWorldBorderStationary = false;

    @Color(
            title = "rendertweaks.color",
            description = "rendertweaks.world-border.stationary.color.description",
            category = "rendertweaks.world-border",
            subcategory = "rendertweaks.world-border.stationary"
    )
    public static GoonColor worldBorderStationaryColor = new GoonColor(2138367 | 0xFF000000);

    @Switch(
            title = "rendertweaks.disable",
            description = "rendertweaks.world-border.shrinking.disable.description",
            category = "rendertweaks.world-border",
            subcategory = "rendertweaks.world-border.shrinking"
    )
    public static boolean disableWorldBorderShrinking = false;

    @Color(
            title = "rendertweaks.color",
            description = "rendertweaks.world-border.shrinking.color.description",
            category = "rendertweaks.world-border",
            subcategory = "rendertweaks.world-border.shrinking"
    )
    public static GoonColor worldBorderShrinkingColor = new GoonColor(16724016 | 0xFF000000);

    @Switch(
            title = "rendertweaks.disable",
            description = "rendertweaks.world-border.growing.disable.description",
            category = "rendertweaks.world-border",
            subcategory = "rendertweaks.world-border.growing"
    )
    public static boolean disableWorldBorderGrowing = false;

    @Color(
            title = "rendertweaks.color",
            description = "rendertweaks.world-border.growing.color.description",
            category = "rendertweaks.world-border",
            subcategory = "rendertweaks.world-border.growing"
    )
    public static GoonColor worldBorderGrowingColor = new GoonColor(4259712 | 0xFF000000);

    @Switch(
            title = "rendertweaks.hide-foliage",
            description = "rendertweaks.hide-foliage.description",
            category = "rendertweaks.blocks"
    )
    public static boolean disableFoliage = false;

    public RenderTweaksConfig() {
        super("rendertweaksv2.json", "/assets/rendertweaks/icon.png", "Render Tweaks", Category.QOL);

        addCallback("enabled", () -> Minecraft.getInstance().execute(Minecraft.getInstance().levelExtractor::allChanged));
        addCallback("disableFoliage", () -> Minecraft.getInstance().execute(Minecraft.getInstance().levelExtractor::allChanged));

        save();
    }
}