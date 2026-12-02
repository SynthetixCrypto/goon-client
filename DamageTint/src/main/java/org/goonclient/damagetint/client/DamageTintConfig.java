package org.goonclient.damagetint.client;

import net.minecraft.client.Minecraft;
import org.goonclient.compose.render.GoonColor;
import org.goonclient.damagetint.DamageTintConstants;
import org.goonclient.damagetint.client.utils.DamageVariant;
import org.goonclient.damagetint.client.utils.OverlayModifier;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.ConfigManager;
import org.goonclient.goonconfig.api.config.v1.Tree;
import org.goonclient.goonconfig.api.config.v1.annotations.Accordion;
import org.goonclient.goonconfig.api.config.v1.annotations.Color;
import org.goonclient.goonconfig.api.config.v1.annotations.Include;
import org.goonclient.goonconfig.api.config.v1.annotations.Info;
import org.goonclient.goonconfig.api.config.v1.annotations.Slider;
import org.goonclient.goonconfig.api.config.v1.annotations.Switch;
import org.goonclient.goonconfig.api.config.v1.serialize.adapter.impl.GoonColorAdapter;

import java.util.Arrays;

public class DamageTintConfig extends Config {

    @Switch(title = "Enable Damage Tint")
    public static boolean enabled = true;

    private static final int defaultColor = 0x4DFF0000;
    private static final int legacyDefaultColor = 1291780096;
    private static final int defaultCritColor = 0x66CFA62B;
    private static final int defaultBlockColor = 0x99000000;

    @Color(title = "Damage Tint Color")
    public static GoonColor colorV2 = new GoonColor(defaultColor);

    @Accordion(title = "Separate Colors Per Damage Type")
    public static class DamageTypeColors {

        @Include
        public static boolean enabled = false;

        //? if >1.8.9 {
        @Info(title = "Colors may be inaccurate on some servers",
                description = "Some servers do not report the damage type correctly, so hits may be tinted with the wrong color or fall back to the main damage tint color.")
        //?} else {
        /*@Info(title = "Critical and blocked hit colors follow what the server shows you")
        *///?}
        public static String warning = "";

        @Color(title = "Melee Damage Color")
        public static GoonColor melee = new GoonColor(defaultColor);

        @Color(title = "Mace Damage Color")
        public static GoonColor mace = new GoonColor(defaultColor);

        @Color(title = "Ranged Damage Color")
        public static GoonColor ranged = new GoonColor(defaultColor);

        @Color(title = "Explosion Damage Color")
        public static GoonColor explosion = new GoonColor(defaultColor);

        @Color(title = "Magic Damage Color")
        public static GoonColor magic = new GoonColor(defaultColor);

        @Color(title = "Critical Hit Color")
        public static GoonColor crit = new GoonColor(defaultCritColor);

        // only shown on 1.8.9
        //~ if =1.8.9 '@Include' -> '@Color(title = "Blocked Hit Color")'
        @Include
        public static GoonColor block = new GoonColor(defaultBlockColor);
    }

    @Switch(title = "Fade Out Damage Tint")
    public static boolean fade = false;

    @Slider(title = "Fade Duration (ticks)", min = 1, max = 10, step = 1)
    public static float fadeDuration = 10;

    @Switch(title = "Fade Out Dead Entities")
    public static boolean fadeDeath = false;

    public static final DamageTintConfig INSTANCE = new DamageTintConfig();

    public DamageTintConfig() {
        super("damagetint.json", "/assets/damagetint/damagetint_dark.svg", DamageTintConstants.NAME, Category.QOL);

        Tree oldConfig = ConfigManager.active().load(id);
        Object oldRaw = oldConfig == null || oldConfig.getProp("color") == null ? null : oldConfig.getProp("color").get();
        GoonColor oldColor = oldRaw == null ? null
                : oldRaw instanceof GoonColor ? (GoonColor) oldRaw
                : new GoonColorAdapter().deserialize(oldRaw);

        for (String option : new String[]{"enabled", "colorV2", "fade",
                "DamageTypeColors.enabled", "DamageTypeColors.melee", "DamageTypeColors.mace",
                "DamageTypeColors.ranged", "DamageTypeColors.explosion", "DamageTypeColors.magic",
                "DamageTypeColors.crit"}) {
            addCallback(option, DamageTintConfig::updateOverlayColors);
        }

        //? if =1.8.9 {
        /*for (String undetectable : new String[]{"DamageTypeColors.melee", "DamageTypeColors.mace",
                "DamageTypeColors.ranged", "DamageTypeColors.explosion", "DamageTypeColors.magic"}) {
            hideIf(undetectable, () -> true);
        }
        *///?}

        if (oldColor != null && (oldColor.getChroma() || oldColor.getRawArgb() != legacyDefaultColor)) {
            colorV2 = oldColor;
        }
        save();
    }

    @Override
    protected void onInitialized(Tree tree) {
        updateOverlayColors();
    }

    public static boolean hasChroma() {
        if (colorV2.getChroma()) {
            return true;
        }

        return DamageTypeColors.enabled
                && (DamageTypeColors.melee.getChroma() || DamageTypeColors.mace.getChroma()
                || DamageTypeColors.ranged.getChroma() || DamageTypeColors.explosion.getChroma()
                || DamageTypeColors.magic.getChroma() || DamageTypeColors.crit.getChroma());
    }

    //? if =1.8.9 {
    /*public static GoonColor colorFor(DamageVariant variant) {
        if (!DamageTypeColors.enabled) {
            return colorV2;
        }

        return switch (variant) {
            case MELEE -> DamageTypeColors.melee;
            case MACE -> DamageTypeColors.mace;
            case RANGED -> DamageTypeColors.ranged;
            case EXPLOSION -> DamageTypeColors.explosion;
            case MAGIC -> DamageTypeColors.magic;
            case CRIT -> DamageTypeColors.crit;
            case BLOCK -> DamageTypeColors.block;
            case OTHER -> colorV2;
        };
    }
    *///?}

    public static void updateOverlayColors() {
        //? if >1.8.9 {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> {
            if (minecraft.gameRenderer != null) {
                applyOverlayColors((OverlayModifier) minecraft.gameRenderer.overlayTexture());
            }
        });
        //?}
    }

    //? if >1.8.9 {
    public static void applyOverlayColors(OverlayModifier overlay) {
        if (!enabled) {
            overlay.damageTint$restoreOverlayColors();
            return;
        }

        int[] columns = new int[DamageVariant.COLUMNS];
        Arrays.fill(columns, colorV2.getArgb());

        if (DamageTypeColors.enabled) {
            columns[DamageVariant.MELEE.column()] = DamageTypeColors.melee.getArgb();
            columns[DamageVariant.MACE.column()] = DamageTypeColors.mace.getArgb();
            columns[DamageVariant.RANGED.column()] = DamageTypeColors.ranged.getArgb();
            columns[DamageVariant.EXPLOSION.column()] = DamageTypeColors.explosion.getArgb();
            columns[DamageVariant.MAGIC.column()] = DamageTypeColors.magic.getArgb();
            columns[DamageVariant.CRIT.column()] = DamageTypeColors.crit.getArgb();
        }

        overlay.damageTint$setOverlayColors(columns, fade);
    }
    //?}
}
