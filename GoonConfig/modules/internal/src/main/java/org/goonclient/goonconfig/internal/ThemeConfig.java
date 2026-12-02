package org.goonclient.goonconfig.internal;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.goonclient.compose.render.GoonColor;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.ConfigManager;
import org.goonclient.goonconfig.api.config.v1.Node;
import org.goonclient.goonconfig.api.config.v1.Property;
import org.goonclient.goonconfig.api.config.v1.Tree;
import org.goonclient.goonconfig.api.config.v1.annotations.Color;
import org.goonclient.goonconfig.api.config.v1.annotations.Dropdown;
import org.goonclient.goonconfig.api.config.v1.annotations.Include;
import org.goonclient.goonconfig.api.config.v1.annotations.Slider;
import org.goonclient.goonconfig.api.config.v1.annotations.Switch;
import org.goonclient.goonconfig.internal.ui.components.AnimationsMotionScale;
import org.goonclient.goonconfig.internal.ui.components.ReducedMotion;
import org.goonclient.goonconfig.internal.ui.shell.ShellAppearance;
import org.goonclient.goonconfig.internal.ui.shell.ShellController;
import org.goonclient.goonconfig.internal.ui.sound.SoundThemeSelection;
import org.goonclient.goonconfig.internal.ui.sound.UiSoundEvent;
import org.goonclient.goonconfig.internal.ui.sound.UiSounds;
import org.goonclient.goonconfig.internal.ui.themes.GlassTint;
import org.goonclient.goonconfig.internal.ui.themes.PaletteAccent;
import org.goonclient.goonconfig.internal.ui.themes.PrefsSync;
import org.goonclient.goonconfig.internal.ui.themes.ProviderKt;
import org.goonclient.goonconfig.internal.ui.themes.ReduceTransparency;

import java.nio.file.Files;
import java.nio.file.Path;

public class ThemeConfig extends Config {
    private static final Logger LOGGER = LogManager.getLogger("Goon Config/Themes");

    private static final String PREFERENCES_ID = "goonconfig.json";

    private static final String[] MOVED_FROM_PREFERENCES = {"uiScale", "pixelGrid", "pageOpacity", "sidebarOpacity", "glowOpacity", "enableBackgroundBlur", "guiOpenAnimation", "guiClosingAnimation", "animationTime", "showPageAnimations", "pageAnimationDuration", "reducedMotion", "showOpeningPageAnimation"};

    private static final String[] ANIMATION_OPTIONS = {"reducedMotion", "guiOpenAnimation", "guiClosingAnimation", "animationTime", "showPageAnimations", "pageAnimationDuration", "showOpeningPageAnimation"};

    private static final String[] TRANSPARENCY_OPTIONS = {"pageOpacity", "sidebarOpacity", "glowOpacity", "enableBackgroundBlur"};

    public static final int SOUND_THEME_MATCH = 0;
    public static final int SOUND_THEME_GOONCONFIG = 1;
    public static final int SOUND_THEME_MINECRAFT = 2;

    @Include
    public static String activeTheme = "Goon Dark";

    @Color(title = "Accent Color", description = "The accent color of the Goon Config Interface", icon = "paintbrush", gradient = true)
    public static GoonColor accentColor = new GoonColor(0xFF2B4BFF);

    @Switch(title = "Animations", description = "Turns every animation in Goon Config on or off", icon = "refresh")
    public static boolean animations = true;

    @Include
    public static boolean goonfrostedRenameApplied = false;

    @Include
    public static boolean preferencesMigrated = false;

    @Slider(
        title = "goonconfig.preferences.ui_scale.title",
        subcategory = "goonconfig.preferences.category.gui",
        min = 50f,
        max = 200f,
        step = 5f,
        description = "goonconfig.preferences.ui_scale.description"
    )
    public static float uiScale = 100f;

    @Switch(
        title = "goonconfig.preferences.reduce_transparency.title",
        subcategory = "goonconfig.preferences.category.gui",
        description = "goonconfig.preferences.reduce_transparency.description"
    )
    public static boolean reduceTransparency = false;

    @Switch(
        title = "goonconfig.preferences.reduced_motion.title",
        subcategory = "goonconfig.preferences.category.animations",
        description = "goonconfig.preferences.reduced_motion.description"
    )
    public static boolean reducedMotion = false;

    @Switch(
        title = "goonconfig.preferences.opening_animation.title",
        subcategory = "goonconfig.preferences.category.animations",
        description = "goonconfig.preferences.opening_animation.description"
    )
    public static boolean guiOpenAnimation = true;

    @Switch(
        title = "goonconfig.preferences.closing_animation.title",
        subcategory = "goonconfig.preferences.category.animations",
        description = "goonconfig.preferences.closing_animation.description"
    )
    public static boolean guiClosingAnimation = true;

    @Slider(
        title = "goonconfig.preferences.opening_time.title",
        subcategory = "goonconfig.preferences.category.animations",
        min = 0.05f,
        max = 2f,
        step = 0.05f,
        description = "goonconfig.preferences.opening_time.description"
    )
    public static float animationTime = 0.6f;

    @Switch(
        title = "goonconfig.preferences.show_page_animations.title",
        subcategory = "goonconfig.preferences.category.animations",
        description = "goonconfig.preferences.show_page_animations.description"
    )
    public static boolean showPageAnimations = true;

    @Slider(
        title = "goonconfig.preferences.page_animation_duration.title",
        subcategory = "goonconfig.preferences.category.animations",
        min = 0.1f,
        max = 0.6f,
        step = 0.05f,
        description = "goonconfig.preferences.page_animation_duration.description"
    )
    public static float pageAnimationDuration = 0.3f;

    @Switch(
        title = "goonconfig.preferences.show_opening_page_animation.title",
        subcategory = "goonconfig.preferences.category.animations",
        description = "goonconfig.preferences.show_opening_page_animation.description"
    )
    public static boolean showOpeningPageAnimation = false;

    @Dropdown(
        title = "goonconfig.preferences.pixel_grid.title",
        subcategory = "goonconfig.preferences.category.advanced",
        options = {
            "goonconfig.preferences.pixel_grid.auto",
            "goonconfig.preferences.pixel_grid.always",
            "goonconfig.preferences.pixel_grid.never"
        },
        description = "goonconfig.preferences.pixel_grid.description"
    )
    public static int pixelGrid = 0;

    @Slider(
        title = "goonconfig.preferences.page_opacity.title",
        subcategory = "goonconfig.preferences.category.advanced",
        min = 0f,
        max = 100f,
        step = 1f,
        description = "goonconfig.preferences.page_opacity.description"
    )
    public static float pageOpacity = 88f;

    @Slider(
        title = "goonconfig.preferences.sidebar_opacity.title",
        subcategory = "goonconfig.preferences.category.advanced",
        min = 0f,
        max = 100f,
        step = 1f,
        description = "goonconfig.preferences.sidebar_opacity.description"
    )
    public static float sidebarOpacity = 80f;

    @Slider(
        title = "goonconfig.preferences.glow_opacity.title",
        subcategory = "goonconfig.preferences.category.advanced",
        min = 0f,
        max = 100f,
        step = 1f,
        description = "goonconfig.preferences.glow_opacity.description"
    )
    public static float glowOpacity = 25f;

    @Switch(
        title = "goonconfig.preferences.background_blur.title",
        subcategory = "goonconfig.preferences.category.advanced",
        description = "goonconfig.preferences.background_blur.description"
    )
    public static boolean enableBackgroundBlur = true;

    @Include
    public static int soundTheme = SOUND_THEME_MATCH;

    @Include
    public static int glassTint = GlassTint.CLEAR;

    @Include
    public static String paletteAccents = "";

    public static ThemeConfig INSTANCE;

    public ThemeConfig() {
        super("themes.json", "assets/goonconfig/brand/goonconfig-icon.svg", "Themes", Category.QOL);
        INSTANCE = this;
    }

    public static void selectSoundTheme(int value) {
        if (INSTANCE == null || INSTANCE.tree == null) {
            soundTheme = value;
            return;
        }
        INSTANCE.getProperty("soundTheme").setAs(value);
        INSTANCE.save();
    }

    public static void selectGlassTint(int value) {
        setIncluded("glassTint", value);
    }

    public static void savePaletteAccents() {
        setIncluded("paletteAccents", PaletteAccent.encode());
    }

    private static void setIncluded(String key, Object value) {
        if (INSTANCE == null || INSTANCE.tree == null) {
            if (key.equals("glassTint")) glassTint = (Integer) value;
            else paletteAccents = (String) value;
            return;
        }
        INSTANCE.getProperty(key).setAs(value);
        INSTANCE.save();
    }

    @Override
    protected void initialize(boolean byConfigManager) {
        if (tree == null) {
            goonfrostedRenameApplied = !Files.exists(ConfigManager.active().getFolder().resolve(id));
            preferencesMigrated = false;
            soundTheme = SOUND_THEME_MATCH;
            reduceTransparency = false;
            glassTint = GlassTint.CLEAR;
            paletteAccents = "";
        }
        super.initialize(byConfigManager);
        if (tree == null) {
            return;
        }
        for (String option : ANIMATION_OPTIONS) hideIf(option, "animations");
        for (String option : TRANSPARENCY_OPTIONS) hideIf(option, () -> reduceTransparency);
        addCallback(
            "pageOpacity", (Number v) -> {
                pageOpacity = v.floatValue();
                updateAppearance();
                return false;
            });
        addCallback(
            "sidebarOpacity", (Number v) -> {
                sidebarOpacity = v.floatValue();
                updateAppearance();
                return false;
            });
        addCallback(
            "glowOpacity", (Number v) -> {
                glowOpacity = v.floatValue();
                updateAppearance();
                return false;
            });
        addCallback(
            "reduceTransparency", (Boolean v) -> {
                reduceTransparency = v;
                ReduceTransparency.setEnabled(v);
                PrefsSync.reduceTransparency(v);
                updateAppearance();
                return false;
            });
        addCallback(
            "animations", (Boolean v) -> {
                AnimationsMotionScale.setAnimations(v);
                ReducedMotion.setEnabled(reducedMotion || !v);
                PrefsSync.animations(v);
                return false;
            });
        addCallback(
            "uiScale", (Number v) -> {
                ProviderKt.setUiScalePercent(v.floatValue());
                PrefsSync.uiScale(v.floatValue());
                return false;
            });
        addCallback(
            "pixelGrid", (Number v) -> {
                ProviderKt.setPixelGridMode(v.intValue());
                return false;
            });
        addCallback(
            "reducedMotion", (Boolean v) -> {
                ReducedMotion.setEnabled(v || !animations);
                PrefsSync.reducedMotion(v);
                return false;
            });
        addCallback(
            "enableBackgroundBlur", (Boolean v) -> {
                PrefsSync.backgroundBlur(v);
                return false;
            });
        addCallback(
            "guiOpenAnimation", (Boolean v) -> {
                PrefsSync.guiOpenAnimation(v);
                return false;
            });
        addCallback(
            "glassTint", (Number v) -> {
                GlassTint.setMode(v.intValue());
                return false;
            });
        addCallback(
            "paletteAccents", (String v) -> {
                PaletteAccent.load(v);
                return false;
            });
        addCallback(
            "soundTheme", (Number v) -> {
                SoundThemeSelection.INSTANCE.setValue(v.intValue());
                UiSounds.onSoundThemeChanged(UiSoundEvent.CLICK);
                return false;
            });
    }

    @Override
    protected void onInitialized(Tree tree) {
        if (!preferencesMigrated) migrateFromPreferences(tree);
        updateAppearance();
        ProviderKt.setUiScalePercent(uiScale);
        ProviderKt.setPixelGridMode(pixelGrid);
        SoundThemeSelection.INSTANCE.setValue(soundTheme);
        GlassTint.setMode(glassTint);
        ReduceTransparency.setEnabled(reduceTransparency);
        PaletteAccent.load(paletteAccents);
        AnimationsMotionScale.setAnimations(animations);
        ReducedMotion.setEnabled(reducedMotion || !animations);
        PrefsSync.sync();
    }

    private static void updateAppearance() {
        ShellAppearance appearance = ShellController.getShared().getAppearance();
        if (reduceTransparency) {
            appearance.update(100f, 100f, 0f);
        } else {
            appearance.update(pageOpacity, sidebarOpacity, glowOpacity);
        }
    }

    private void migrateFromPreferences(Tree tree) {
        Path legacy = ConfigManager.active().getFolder().resolve(PREFERENCES_ID);
        if (Files.exists(legacy)) {
            Tree old = null;
            try {
                old = ConfigManager.active().getNoRegister(legacy);
            } catch (Exception e) {
                LOGGER.error("Failed to read {} to move appearance settings into {}, retrying on the next load", PREFERENCES_ID, id, e);
                return;
            }
            if (old != null) {
                for (String key : MOVED_FROM_PREFERENCES) {
                    Node value = old.get(key);
                    if (!(value instanceof Property)) continue;
                    try {
                        getProperty(tree, key).overwrite(value, false, false, null);
                    } catch (Exception e) {
                        LOGGER.error("Failed to move {} from {} into {}", key, PREFERENCES_ID, id, e);
                    }
                }
            }
        }
        preferencesMigrated = true;
        save();
    }
}
