package org.codeberg.chromatic.countdown.config;

import org.goonclient.compose.render.GoonColor;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.annotations.Color;
import org.goonclient.goonconfig.api.config.v1.annotations.Dropdown;
import org.goonclient.goonconfig.api.config.v1.annotations.Slider;
import org.goonclient.goonconfig.api.config.v1.annotations.Switch;
import org.goonclient.goonconfig.api.config.v1.annotations.Text;

public class TntCountdownConfig extends Config {

    @Switch(
            title = "Enabled",
            description = "Toggles the countdown shown above primed TNT."
    )
    public static boolean enabled = true;

    @Dropdown(
            title = "Time Display Units",
            options = { "Milliseconds", "Ticks", "Seconds" },
            description = "Determines whether the countdown is shown in milliseconds, ticks, or seconds."
    )
    public static int timeDisplayUnits = 2;

    @Text(
            title = "Countdown Text Format",
            description = "Controls how the countdown text is displayed. Use '%VALUE%' to insert the remaining time."
    )
    public static String countdownTextFormat = "%VALUE%";

    @Slider(
            title = "Decimal Precision",
            description = "Sets how many decimal places are shown when displaying the countdown value.",
            max = 3.0f, step = 1f
    )
    public static int decimalPrecision = 2;

    //? if 1.8.9 {
    /*@Slider(
            title = "Fuse Offset",
            description = "Ticks to add or remove so the countdown matches the server's TNT fuse.",
            min = -80f, max = 80f, step = 1f
    )
    public static int fuseOffset = 0;
    *///?}

    @Color(
            title = "Start Color",
            description = "The color used when the countdown begins.",
            alpha = false, subcategory = "Color"
    )
    public static GoonColor startColor = new GoonColor(0xFF00FF00);

    @Color(
            title = "End Color",
            description = "The color the countdown gradually fades into as it approaches zero.",
            alpha = false, subcategory = "Color"
    )
    public static GoonColor endColor = new GoonColor(0xFFFF0000);

    public TntCountdownConfig() {
        super("countdown.json", "TNTCountdown", Config.Category.QOL);
    }
}
