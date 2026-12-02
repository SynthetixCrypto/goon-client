package org.goonclient.goonconfig.internal;

import kotlin.jvm.functions.Function1;
import org.goonclient.goonconfig.api.config.v1.Config;
import org.goonclient.goonconfig.api.config.v1.ConfigManager;
import org.goonclient.goonconfig.api.config.v1.Node;
import org.goonclient.goonconfig.api.config.v1.Property;
import org.goonclient.goonconfig.api.config.v1.Tree;
import org.goonclient.goonconfig.api.config.v1.annotations.Dropdown;
import org.goonclient.goonconfig.api.config.v1.annotations.Include;
import org.goonclient.goonconfig.api.config.v1.annotations.Keybind;
import org.goonclient.goonconfig.api.config.v1.annotations.Number;
import org.goonclient.goonconfig.api.config.v1.annotations.Slider;
import org.goonclient.goonconfig.api.config.v1.annotations.Switch;
import org.goonclient.goonconfig.api.hud.v1.HudManager;
import org.goonclient.goonconfig.api.platform.v1.Keys;
import org.goonclient.goonconfig.api.platform.v1.Platform;
import org.goonclient.goonconfig.api.ui.v1.keybind.BindNotInScreen;
import org.goonclient.goonconfig.api.ui.v1.keybind.GoonConfigKeybind;
import org.goonclient.goonconfig.api.ui.v1.keybind.KeyModifiers;
import org.goonclient.goonconfig.api.ui.v1.keybind.KeyPressMode;
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindManager;
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindUtils;
import org.goonclient.goonconfig.internal.ui.hud.screens.HudDesignSession;
import org.goonclient.goonconfig.internal.ui.shell.ShellState;
import org.goonclient.goonconfig.internal.ui.sound.UiSounds;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

public class GoonConfigConfig extends Config {
    private static final Keys KEYS = Platform.compatibility().keys();
    private static final byte HUD_ACTION_MODS = KeybindUtils.getActionModifier();
    private static final byte HUD_REDO_MODS = (byte) (HUD_ACTION_MODS | KeyModifiers.SHIFT);

    // the open action comes from the minecraft module via setOpenAction since it cannot be serialized
    @Keybind(
        title = "goonconfig.preferences.keybind.title",
        subcategory = "goonconfig.preferences.category.gui",
        description = "goonconfig.preferences.keybind.description"
    )
    public static GoonConfigKeybind goonConfigKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyRightShift()}, null, KeyModifiers.NONE, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.minimal_keybind.title",
        subcategory = "goonconfig.preferences.category.gui",
        description = "goonconfig.preferences.minimal_keybind.description"
    )
    public static GoonConfigKeybind minimalMenuKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyBackslash()}, null, KeyModifiers.NONE, 0L, pressed -> true);

    @Switch(
        title = "goonconfig.preferences.keybind_closes_gui.title",
        subcategory = "goonconfig.preferences.category.gui",
        description = "goonconfig.preferences.keybind_closes_gui.description"
    )
    public static boolean keybindClosesGui = false;

    @Switch(
        title = "goonconfig.preferences.hud_first.title",
        subcategory = "goonconfig.preferences.category.gui",
        description = "goonconfig.preferences.hud_first.description"
    )
    public static boolean hudFirst = true;

    @Keybind(
        title = "goonconfig.preferences.hud_settings_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_settings_keybind.description"
    )
    public static GoonConfigKeybind hudSettingsKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyE()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_visibility_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_visibility_keybind.description"
    )
    public static GoonConfigKeybind hudVisibilityKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyH()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_lock_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_lock_keybind.description"
    )
    public static GoonConfigKeybind hudLockKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyL()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_copy_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_copy_keybind.description"
    )
    public static GoonConfigKeybind hudCopyKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyC()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_cut_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_cut_keybind.description"
    )
    public static GoonConfigKeybind hudCutKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyX()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_paste_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_paste_keybind.description"
    )
    public static GoonConfigKeybind hudPasteKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyV()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_duplicate_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_duplicate_keybind.description"
    )
    public static GoonConfigKeybind hudDuplicateKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyD()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_reset_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_reset_keybind.description"
    )
    public static GoonConfigKeybind hudResetKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyR()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_delete_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_delete_keybind.description"
    )
    public static GoonConfigKeybind hudDeleteKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyDelete()}, null, KeyModifiers.NONE, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_select_all_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_select_all_keybind.description"
    )
    public static GoonConfigKeybind hudSelectAllKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyA()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_undo_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_undo_keybind.description"
    )
    public static GoonConfigKeybind hudUndoKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyZ()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_redo_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_redo_keybind.description"
    )
    public static GoonConfigKeybind hudRedoKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyZ()}, null, HUD_REDO_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_redo_alt_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_redo_alt_keybind.description"
    )
    public static GoonConfigKeybind hudRedoAltKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyY()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_shortcuts_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_shortcuts_keybind.description"
    )
    public static GoonConfigKeybind hudShortcutsKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyF1()}, null, KeyModifiers.NONE, 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.hud_shortcuts_alt_keybind.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_shortcuts_alt_keybind.description"
    )
    public static GoonConfigKeybind hudShortcutsAltKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeySlash()}, null, HUD_ACTION_MODS, 0L, pressed -> true);

    @Switch(
        title = "goonconfig.preferences.hud_show_keybind_hints.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_show_keybind_hints.description"
    )
    public static boolean showKeybindHints = true;

    @Switch(
        title = "goonconfig.preferences.hud_marquee_anim.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        description = "goonconfig.preferences.hud_marquee_anim.description"
    )
    public static boolean marqueeSelectionAnim = true;

    @Slider(
        title = "goonconfig.preferences.hud_marquee_anim_duration.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        min = 50f,
        max = 500f,
        step = 10f,
        description = "goonconfig.preferences.hud_marquee_anim_duration.description"
    )
    public static float marqueeSelectionAnimDuration = 150f;

    @Keybind(
        title = "goonconfig.preferences.hud_toggle_all_keybind.title",
        subcategory = "goonconfig.preferences.category.huds",
        description = "goonconfig.preferences.hud_toggle_all_keybind.description"
    )
    public static GoonConfigKeybind hudToggleAllKeybind =
        new GoonConfigKeybind(null, null, KeyModifiers.NONE, 0L, pressed -> true);

    @Dropdown(
        title = "goonconfig.preferences.hud_toggle_all_mode.title",
        subcategory = "goonconfig.preferences.category.huds",
        options = {
            "goonconfig.preferences.key_mode.held",
            "goonconfig.preferences.key_mode.toggle",
            "goonconfig.preferences.key_mode.quick_press"
        },
        description = "goonconfig.preferences.hud_toggle_all_mode.description"
    )
    public static KeyPressMode hudToggleAllKeyMode = KeyPressMode.Held;

    @Slider(
        title = "goonconfig.preferences.hud_toggle_all_hold_threshold.title",
        subcategory = "goonconfig.preferences.category.huds",
        min = 50f,
        max = 1000f,
        step = 50f,
        description = "goonconfig.preferences.hud_toggle_all_hold_threshold.description"
    )
    public static float hudToggleAllHoldThreshold = 300f;

    @Slider(
        title = "goonconfig.preferences.hud_drag_ui_opacity.title",
        subcategory = "goonconfig.preferences.category.hud_editor",
        min = 0f,
        max = 100f,
        step = 5f,
        description = "goonconfig.preferences.hud_drag_ui_opacity.description"
    )
    public static float hudDragUiOpacity = 60f;

    @Switch(
        title = "goonconfig.preferences.pause_game.title",
        subcategory = "goonconfig.preferences.category.gui",
        description = "goonconfig.preferences.pause_game.description"
    )
    public static boolean pauseGame = false;

    @Dropdown(
        title = "goonconfig.preferences.remember_last_page.title",
        subcategory = "goonconfig.preferences.category.gui",
        options = {
            "goonconfig.preferences.remember_last_page.never",
            "goonconfig.preferences.remember_last_page.15_seconds",
            "goonconfig.preferences.remember_last_page.1_minute",
            "goonconfig.preferences.remember_last_page.5_minutes",
            "goonconfig.preferences.remember_last_page.always"
        },
        description = "goonconfig.preferences.remember_last_page.description"
    )
    public static int rememberLastPage = 1;

    @Include
    private static int openingBehavior = -1;

    @Include
    private static float timeBeforeReset = 15f;

    @Include
    public static boolean hudEditorTourSeen = false;

    @Include
    public static boolean percentMigrated = false;

    /**
     * Set once {@link #hudFirst} has been switched on for a config saved before Goon Config made it the default
     */
    @Include
    private static boolean hudFirstDefaulted = false;

    @Switch(
        title = "goonconfig.preferences.restore_hud_editor.title",
        subcategory = "goonconfig.preferences.category.gui",
        description = "goonconfig.preferences.restore_hud_editor.description"
    )
    public static boolean restoreHudEditor = false;

    @Switch(
        title = "goonconfig.preferences.show_option_action_buttons.title",
        subcategory = "goonconfig.preferences.category.gui",
        description = "goonconfig.preferences.show_option_action_buttons.description"
    )
    public static boolean showOptionActionButtons = true;

    @Switch(
        title = "goonconfig.preferences.instant_search.title",
        subcategory = "goonconfig.preferences.category.search",
        description = "goonconfig.preferences.instant_search.description"
    )
    public static boolean instantSearch = true;

    @Switch(
        title = "goonconfig.preferences.animate_search_results.title",
        subcategory = "goonconfig.preferences.category.search",
        description = "goonconfig.preferences.animate_search_results.description"
    )
    public static boolean animateSearchResults = false;

    @Keybind(
        title = "goonconfig.preferences.search_keybind.title",
        subcategory = "goonconfig.preferences.category.search",
        description = "goonconfig.preferences.search_keybind.description"
    )
    public static GoonConfigKeybind searchKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyF()}, null, KeybindUtils.getActionModifier(), 0L, pressed -> true);

    @Keybind(
        title = "goonconfig.preferences.palette_keybind.title",
        subcategory = "goonconfig.preferences.category.search",
        description = "goonconfig.preferences.palette_keybind.description"
    )
    public static GoonConfigKeybind paletteKeybind =
        new GoonConfigKeybind(new int[] {KEYS.getKeyK()}, null, KeybindUtils.getActionModifier(), 0L, pressed -> true);

    @Number(
        title = "goonconfig.preferences.search_distance.title",
        subcategory = "goonconfig.preferences.category.search",
        min = 0f,
        max = 10f,
        description = "goonconfig.preferences.search_distance.description"
    )
    public static int searchDistance = 2;

    @Switch(
        title = "goonconfig.preferences.ui_sounds.title",
        subcategory = "goonconfig.preferences.category.sounds",
        description = "goonconfig.preferences.ui_sounds.description"
    )
    public static boolean enableUISounds = true;

    @Switch(
        title = "goonconfig.preferences.menu_sounds.title",
        subcategory = "goonconfig.preferences.category.sounds",
        description = "goonconfig.preferences.menu_sounds.description"
    )
    public static boolean enableUIMenuSounds = true;

    @Switch(
        title = "goonconfig.preferences.click_sounds.title",
        subcategory = "goonconfig.preferences.category.sounds",
        description = "goonconfig.preferences.click_sounds.description"
    )
    public static boolean enableUIClickSounds = true;

    @Switch(
        title = "goonconfig.preferences.slider_sounds.title",
        subcategory = "goonconfig.preferences.category.sounds",
        description = "goonconfig.preferences.slider_sounds.description"
    )
    public static boolean enableUISliderSounds = true;

    @Switch(
        title = "goonconfig.preferences.hud_editor_sounds.title",
        subcategory = "goonconfig.preferences.category.sounds",
        description = "goonconfig.preferences.hud_editor_sounds.description"
    )
    public static boolean enableHudEditorSounds = true;

    @Switch(
        title = "goonconfig.preferences.ui_ambience.title",
        subcategory = "goonconfig.preferences.category.sounds",
        description = "goonconfig.preferences.ui_ambience.description"
    )
    public static boolean enableUIAmbience = true;

    @Switch(
        title = "goonconfig.preferences.duck_music.title",
        subcategory = "goonconfig.preferences.category.sounds",
        description = "goonconfig.preferences.duck_music.description"
    )
    public static boolean enableUIMusicDucking = true;

    @Slider(
        title = "goonconfig.preferences.ui_sound_volume.title",
        subcategory = "goonconfig.preferences.category.sounds",
        min = 0f,
        max = 100f,
        step = 5f,
        description = "goonconfig.preferences.ui_sound_volume.description"
    )
    public static float uiSoundVolume = 100f;

    @Slider(
        title = "goonconfig.preferences.ui_ambience_volume.title",
        subcategory = "goonconfig.preferences.category.sounds",
        min = 0f,
        max = 100f,
        step = 5f,
        description = "goonconfig.preferences.ui_ambience_volume.description"
    )
    public static float uiAmbienceVolume = 100f;

    @Switch(
        title = "goonconfig.preferences.show_first_launch_message.title",
        subcategory = "goonconfig.preferences.category.general",
        description = "goonconfig.preferences.show_first_launch_message.description"
    )
    public static boolean showFirstLaunchMessage = true;

    @Switch(
        title = "goonconfig.preferences.profile_switch_toast.title",
        subcategory = "goonconfig.preferences.category.general",
        description = "goonconfig.preferences.profile_switch_toast.description"
    )
    public static boolean profileSwitchToast = true;

    /**
     * The live instance used to persist programmatic changes such as {@link #markFirstLaunchShown()}
     */
    public static GoonConfigConfig INSTANCE;

    /**
     * The action run when {@link #goonConfigKeybind} is pressed
     * <p>
     * Held here rather than on the keybind because deserialization rebuilds the keybind with a null action
     */
    private static Function1<Boolean, Boolean> openAction;

    /**
     * The keybind currently registered with the {@link KeybindManager} rebuilt whenever the keys or action change
     */
    private static GoonConfigKeybind registeredKeybind;

    /**
     * The action run when {@link #minimalMenuKeybind} is pressed and the keybind registered for it
     */
    private static Function1<Boolean, Boolean> minimalOpenAction;
    private static final AtomicReference<GoonConfigKeybind> registeredMinimalKeybind = new AtomicReference<>();

    /**
     * The keybind registered with the {@link KeybindManager} for duplicating the selected HUD in the design studio
     */
    private static GoonConfigKeybind registeredHudDuplicateKeybind;

    /**
     * The keybind registered with the {@link KeybindManager} for focusing the search field
     */
    private static GoonConfigKeybind registeredSearchKeybind;

    private static GoonConfigKeybind registeredPaletteKeybind;

    /**
     * The keybinds registered with the {@link KeybindManager} for the remaining HUD editor actions
     */
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudSettingsKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudVisibilityKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudResetKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudCopyKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudCutKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudPasteKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudDeleteKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudSelectAllKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudLockKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudUndoKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudRedoKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudRedoAltKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudShortcutsKeybind = new AtomicReference<>();
    private static final AtomicReference<GoonConfigKeybind>
        registeredHudShortcutsAltKeybind = new AtomicReference<>();

    /**
     * The keybind registered with the {@link KeybindManager} for temporarily hiding every HUD
     */
    private static GoonConfigKeybind registeredHudToggleAllKeybind;

    public GoonConfigConfig() {
        super("goonconfig.json", "assets/goonconfig/brand/goonconfig-icon.svg", "Goon Config", Category.QOL);
        INSTANCE = this;
    }

    @Override
    protected void initialize(boolean byConfigManager) {
        boolean hadPreferences = false;
        if (tree == null) {
            percentMigrated = false;
            uiSoundVolume = 100f;
            uiAmbienceVolume = 100f;
            hudDragUiOpacity = 60f;
            hadPreferences = Files.exists(ConfigManager.active().getFolder().resolve(id));
        }
        super.initialize(byConfigManager);
        if (tree == null) {
            return;
        }
        migrateOpeningBehavior();
        defaultToHudFirst();
        addDependency(
            "restoreHudEditor",
            "Remember last page",
            () -> rememberLastPage != REMEMBER_NEVER ? Property.Display.SHOWN : Property.Display.DISABLED);
        migrateToPercent(hadPreferences);
        for (String option : SOUND_OPTIONS) hideIf(option, "enableUISounds");
        hideIf("enableUIMusicDucking", "enableUIAmbience");
        hideIf("uiAmbienceVolume", "enableUIAmbience");
        hideIf("marqueeSelectionAnimDuration", "marqueeSelectionAnim");
        for (String option : KEYBINDS_PAGE_ONLY) getProperty(option).addMetadata("keybindsPageOnly", true);
        addCallback(
            "enableUIAmbience", (Boolean v) -> {
                UiSounds.refreshAmbience();
                return false;
            });
        addCallback(
            "enableUIMusicDucking", (Boolean v) -> {
                UiSounds.refreshAmbience();
                return false;
            });
        addCallback(
            "uiAmbienceVolume", (Float v) -> {
                UiSounds.refreshAmbience();
                return false;
            });
        // also refreshed once below because a keybind loaded from disk carries no action
        addCallback(
            "goonConfigKeybind", (GoonConfigKeybind kb) -> {
                refreshKeybind(kb);
                return false;
            });
        refreshKeybind(goonConfigKeybind);
        addCallback(
            "minimalMenuKeybind", (GoonConfigKeybind kb) -> {
                refreshMinimalKeybind();
                return false;
            });
        refreshMinimalKeybind();
        addCallback(
            "searchKeybind", (GoonConfigKeybind kb) -> {
                refreshSearchKeybind();
                return false;
            });
        refreshSearchKeybind();
        addCallback(
            "paletteKeybind", (GoonConfigKeybind kb) -> {
                refreshPaletteKeybind();
                return false;
            });
        refreshPaletteKeybind();
        addCallback(
            "hudDuplicateKeybind", (GoonConfigKeybind kb) -> {
                refreshHudDuplicateKeybind();
                return false;
            });
        refreshHudDuplicateKeybind();
        addCallback(
            "hudSettingsKeybind", (GoonConfigKeybind kb) -> {
                refreshHudSettingsKeybind();
                return false;
            });
        refreshHudSettingsKeybind();
        addCallback(
            "hudVisibilityKeybind", (GoonConfigKeybind kb) -> {
                refreshHudVisibilityKeybind();
                return false;
            });
        refreshHudVisibilityKeybind();
        addCallback(
            "hudResetKeybind", (GoonConfigKeybind kb) -> {
                refreshHudResetKeybind();
                return false;
            });
        refreshHudResetKeybind();
        addCallback(
            "hudCopyKeybind", (GoonConfigKeybind kb) -> {
                refreshHudCopyKeybind();
                return false;
            });
        refreshHudCopyKeybind();
        addCallback(
            "hudCutKeybind", (GoonConfigKeybind kb) -> {
                refreshHudCutKeybind();
                return false;
            });
        refreshHudCutKeybind();
        addCallback(
            "hudPasteKeybind", (GoonConfigKeybind kb) -> {
                refreshHudPasteKeybind();
                return false;
            });
        refreshHudPasteKeybind();
        addCallback(
            "hudDeleteKeybind", (GoonConfigKeybind kb) -> {
                refreshHudDeleteKeybind();
                return false;
            });
        refreshHudDeleteKeybind();
        addCallback(
            "hudSelectAllKeybind", (GoonConfigKeybind kb) -> {
                refreshHudSelectAllKeybind();
                return false;
            });
        refreshHudSelectAllKeybind();
        addCallback(
            "hudLockKeybind", (GoonConfigKeybind kb) -> {
                refreshHudLockKeybind();
                return false;
            });
        refreshHudLockKeybind();
        addCallback(
            "hudUndoKeybind", (GoonConfigKeybind kb) -> {
                refreshHudUndoKeybind();
                return false;
            });
        refreshHudUndoKeybind();
        addCallback(
            "hudRedoKeybind", (GoonConfigKeybind kb) -> {
                refreshHudRedoKeybind();
                return false;
            });
        refreshHudRedoKeybind();
        addCallback(
            "hudRedoAltKeybind", (GoonConfigKeybind kb) -> {
                refreshHudRedoAltKeybind();
                return false;
            });
        refreshHudRedoAltKeybind();
        addCallback(
            "hudShortcutsKeybind", (GoonConfigKeybind kb) -> {
                refreshHudShortcutsKeybind();
                return false;
            });
        refreshHudShortcutsKeybind();
        addCallback(
            "hudShortcutsAltKeybind", (GoonConfigKeybind kb) -> {
                refreshHudShortcutsAltKeybind();
                return false;
            });
        refreshHudShortcutsAltKeybind();
        addCallback(
            "hudToggleAllKeybind", (GoonConfigKeybind kb) -> {
                refreshHudToggleAllKeybind();
                return false;
            });
        refreshHudToggleAllKeybind();
        addCallback(
            "hudToggleAllKeyMode", (KeyPressMode mode) -> {
                HudManager.resetAllHudsKey();
                return false;
            });
        addDependency(
            "hudToggleAllHoldThreshold",
            "Mode",
            () -> hudToggleAllKeyMode == KeyPressMode.QuickPress ? Property.Display.SHOWN : Property.Display.DISABLED);
    }

    /**
     * Rebuilds the keybind which temporarily hides every HUD
     * <p>
     * Built as a {@link BindNotInScreen} so it never fires while a screen is open
     */
    private static void refreshHudToggleAllKeybind() {
        if (registeredHudToggleAllKeybind != null) {
            KeybindManager.unregister(registeredHudToggleAllKeybind);
            registeredHudToggleAllKeybind = null;
        }
        HudManager.resetAllHudsKey();
        GoonConfigKeybind src = hudToggleAllKeybind;
        if (src == null || !src.isBound()) {
            return;
        }
        registeredHudToggleAllKeybind = KeybindManager.register(new BindNotInScreen(
            src.getKeyCodes(),
            src.getMouseBtns(),
            src.getMods(),
            0L,
            pressed -> {
                HudManager.allHudsKeyInput(pressed, hudToggleAllKeyMode, (long) hudToggleAllHoldThreshold);
                return true;
            }));
    }

    private static final String[] SOUND_OPTIONS = {"enableUIMenuSounds", "enableUIClickSounds", "enableUISliderSounds", "enableHudEditorSounds", "uiSoundVolume"};

    private static final String[] KEYBINDS_PAGE_ONLY = {
        "searchKeybind", "paletteKeybind", "hudSettingsKeybind", "hudVisibilityKeybind", "hudLockKeybind", "hudCopyKeybind", "hudCutKeybind",
        "hudPasteKeybind", "hudDuplicateKeybind", "hudResetKeybind", "hudDeleteKeybind", "hudSelectAllKeybind",
        "hudUndoKeybind", "hudRedoKeybind", "hudRedoAltKeybind", "hudShortcutsKeybind", "hudShortcutsAltKeybind"
    };

    /**
     * Goon Config opens on the HUD with the launcher in the middle, so a config saved while the menu opened first
     * is moved over once; turning it off afterwards sticks
     */
    private void defaultToHudFirst() {
        if (hudFirstDefaulted) return;
        hudFirst = true;
        hudFirstDefaulted = true;
        save();
    }

    private void migrateToPercent(boolean hadPreferences) {
        if (percentMigrated) return;
        Float saved;
        Float legacy;
        try {
            saved = hadPreferences ? storedNumber(id, "hudDragUiOpacity") : null;
            legacy = storedNumber("themes.json", "hudDragUiOpacity");
        } catch (Exception e) {
            return;
        }
        if (saved == null || saved <= 1f) {
            if (legacy != null) hudDragUiOpacity = toPercent(legacy);
            else if (saved != null) hudDragUiOpacity = toPercent(saved);
        }
        uiSoundVolume = toPercent(uiSoundVolume);
        uiAmbienceVolume = toPercent(uiAmbienceVolume);
        percentMigrated = true;
        save();
    }

    private static float toPercent(float value) {
        return value <= 1f ? value * 100f : value;
    }

    private static Float storedNumber(String file, String key) throws Exception {
        Path path = ConfigManager.active().getFolder().resolve(file);
        if (!Files.exists(path)) return null;
        Tree stored = ConfigManager.active().getNoRegister(path);
        Node value = stored == null ? null : stored.get(key);
        if (!(value instanceof Property)) return null;
        Object raw = ((Property<?>) value).getAs();
        return raw instanceof java.lang.Number ? ((java.lang.Number) raw).floatValue() : null;
    }

    private static final int REMEMBER_NEVER = 0;
    private static final int REMEMBER_ALWAYS = 4;
    private static final long[] REMEMBER_LAST_PAGE_SECONDS = {15L, 60L, 300L};

    public static boolean remembersPageClosedAt(long closedAt) {
        int option = rememberLastPage;
        if (option <= REMEMBER_NEVER) return false;
        if (option >= REMEMBER_ALWAYS) return true;
        return closedAt > 0L && System.currentTimeMillis() - closedAt <= REMEMBER_LAST_PAGE_SECONDS[option - 1] * 1000L;
    }

    private void migrateOpeningBehavior() {
        if (openingBehavior < 0) return;
        switch (openingBehavior) {
            case 2: // previous page
                rememberLastPage = REMEMBER_ALWAYS;
                break;
            case 3: // smart reset, 37.5 is halfway between 15 seconds and 1 minute
                rememberLastPage = timeBeforeReset > 37.5f ? 2 : 1;
                break;
            default: // mods or preferences
                rememberLastPage = REMEMBER_NEVER;
        }
        openingBehavior = -1;
        save();
    }

    /** When the GoonConfig keybind last closed the GUI so the same press cannot immediately reopen it */
    private static volatile long keybindClosedAt = 0L;

    /** How long a keybind-driven close blocks the open action for */
    private static final long KEYBIND_CLOSE_GRACE_MS = 300L;

    /**
     * Records that the GoonConfig keybind just closed the GUI
     * <p>
     * The keybind manager evaluates presses at the end of a frame after the screen has been drawn so without this
     * mark the same press would reopen the GUI when the closing animation is disabled
     *
     * @see #consumeKeybindClose()
     */
    public static void notifyKeybindClosedGui() {
        keybindClosedAt = System.currentTimeMillis();
    }

    /**
     * True if the press being handled is the one that just closed the GUI
     * <p>
     * Consumes the mark so only the first press after a close is dropped
     */
    public static boolean consumeKeybindClose() {
        long at = keybindClosedAt;
        if (at == 0L) return false;
        keybindClosedAt = 0L;
        return System.currentTimeMillis() - at <= KEYBIND_CLOSE_GRACE_MS;
    }

    /**
     * Supplies the action run when the GoonConfig keybind is pressed
     * <p>
     * Called by the minecraft module because the action references platform classes this module cannot depend on
     *
     * @see #openAction
     */
    public static void setOpenAction(Function1<Boolean, Boolean> action) {
        openAction = action;
        refreshKeybind(goonConfigKeybind);
    }

    /**
     * Supplies the action run when {@link #minimalMenuKeybind} is pressed, see {@link #setOpenAction}
     */
    public static void setMinimalOpenAction(Function1<Boolean, Boolean> action) {
        minimalOpenAction = action;
        refreshMinimalKeybind();
    }

    private static void refreshMinimalKeybind() {
        if (minimalOpenAction == null) return;
        refreshHudEditorKeybind(minimalMenuKeybind, registeredMinimalKeybind, minimalOpenAction);
    }

    /**
     * Rebuilds the registered keybind from {@code src}'s GLFW keys plus {@link #openAction} and re-registers it
     * with the {@link KeybindManager}
     */
    private static void refreshKeybind(GoonConfigKeybind src) {
        if (registeredKeybind != null) {
            KeybindManager.unregister(registeredKeybind);
            registeredKeybind = null;
        }
        if (src == null || openAction == null || !src.isBound()) {
            return;
        }
        registeredKeybind = new GoonConfigKeybind(
            src.getKeyCodes(),
            src.getMouseBtns(),
            src.getMods(),
            src.getDurationNanos(),
            openAction);
        KeybindManager.register(registeredKeybind);
    }

    private static void refreshPaletteKeybind() {
        if (registeredPaletteKeybind != null) {
            KeybindManager.unregister(registeredPaletteKeybind);
            registeredPaletteKeybind = null;
        }
        GoonConfigKeybind src = paletteKeybind;
        if (src == null || !src.isBound()) {
            return;
        }
        registeredPaletteKeybind = new GoonConfigKeybind(
            src.getKeyCodes(),
            src.getMouseBtns(),
            src.getMods(),
            src.getDurationNanos(),
            ShellState::handlePaletteKeybind);
        registeredPaletteKeybind.setFiresWhileTyping(true);
        KeybindManager.register(registeredPaletteKeybind);
    }

    /**
     * Rebuilds the registered search keybind from {@code searchKeybind}'s GLFW keys and re-registers it
     * with the {@link KeybindManager}
     * <p>
     * The action is resolved here rather than stored on the keybind so it survives deserialization, and it fires
     * while typing so it still works with a text field focused
     */
    private static void refreshSearchKeybind() {
        if (registeredSearchKeybind != null) {
            KeybindManager.unregister(registeredSearchKeybind);
            registeredSearchKeybind = null;
        }
        GoonConfigKeybind src = searchKeybind;
        if (src == null || !src.isBound()) {
            return;
        }
        registeredSearchKeybind = new GoonConfigKeybind(
            src.getKeyCodes(),
            src.getMouseBtns(),
            src.getMods(),
            src.getDurationNanos(),
            ShellState::handleSearchKeybind);
        registeredSearchKeybind.setFiresWhileTyping(true);
        KeybindManager.register(registeredSearchKeybind);
    }

    /**
     * Rebuilds the registered duplicate-HUD keybind from {@code hudDuplicateKeybind}'s GLFW keys and re-registers it
     * with the {@link KeybindManager}
     * <p>
     * The action is resolved here rather than stored on the keybind so it survives deserialization
     */
    private static void refreshHudDuplicateKeybind() {
        if (registeredHudDuplicateKeybind != null) {
            KeybindManager.unregister(registeredHudDuplicateKeybind);
            registeredHudDuplicateKeybind = null;
        }
        GoonConfigKeybind src = hudDuplicateKeybind;
        if (src == null || !src.isBound()) {
            return;
        }
        registeredHudDuplicateKeybind = new GoonConfigKeybind(
            src.getKeyCodes(),
            src.getMouseBtns(),
            src.getMods(),
            src.getDurationNanos(),
            HudDesignSession::handleDuplicate);
        KeybindManager.register(registeredHudDuplicateKeybind);
    }

    /**
     * Rebuilds one of the additional HUD editor keybinds from its config field's GLFW keys and re-registers it
     * with the {@link KeybindManager}
     * <p>
     * The action is resolved here rather than stored on the keybind so it survives deserialization
     */
    private static void refreshHudEditorKeybind(
        GoonConfigKeybind src,
        AtomicReference<GoonConfigKeybind> slot,
        Function1<Boolean, Boolean> action) {
        refreshHudEditorKeybind(src, slot, action, false);
    }

    private static void refreshHudEditorKeybind(
        GoonConfigKeybind src,
        AtomicReference<GoonConfigKeybind> slot,
        Function1<Boolean, Boolean> action,
        boolean strictShift) {
        GoonConfigKeybind old = slot.getAndSet(null);
        if (old != null) {
            KeybindManager.unregister(old);
        }
        if (src == null || !src.isBound()) {
            return;
        }
        GoonConfigKeybind keybind = new GoonConfigKeybind(
            src.getKeyCodes(),
            src.getMouseBtns(),
            src.getMods(),
            src.getDurationNanos(),
            action) {
            @Override
            public boolean test(Set<Integer> downKeys, Set<Integer> downMouse, byte currentMods) {
                // a keybind matches with extra modifiers held, so Ctrl+Shift+Z would undo as well as redo
                boolean extraShift = (currentMods & KeyModifiers.SHIFT) != 0 && (getMods() & KeyModifiers.SHIFT) == 0;
                return !(strictShift && extraShift) && super.test(downKeys, downMouse, currentMods);
            }
        };
        KeybindManager.register(keybind);
        slot.set(keybind);
    }

    private static void refreshHudSettingsKeybind() {
        refreshHudEditorKeybind(
            hudSettingsKeybind,
            registeredHudSettingsKeybind,
            HudDesignSession::handleOpenSettings);
    }

    private static void refreshHudVisibilityKeybind() {
        refreshHudEditorKeybind(
            hudVisibilityKeybind,
            registeredHudVisibilityKeybind,
            HudDesignSession::handleToggleVisibility);
    }

    private static void refreshHudResetKeybind() {
        refreshHudEditorKeybind(
            hudResetKeybind,
            registeredHudResetKeybind,
            HudDesignSession::handleReset);
    }

    private static void refreshHudCopyKeybind() {
        refreshHudEditorKeybind(
            hudCopyKeybind,
            registeredHudCopyKeybind,
            HudDesignSession::handleCopy);
    }

    private static void refreshHudCutKeybind() {
        refreshHudEditorKeybind(
            hudCutKeybind,
            registeredHudCutKeybind,
            HudDesignSession::handleCut);
    }

    private static void refreshHudPasteKeybind() {
        refreshHudEditorKeybind(
            hudPasteKeybind,
            registeredHudPasteKeybind,
            HudDesignSession::handlePaste);
    }

    private static void refreshHudDeleteKeybind() {
        refreshHudEditorKeybind(
            hudDeleteKeybind,
            registeredHudDeleteKeybind,
            HudDesignSession::handleDelete);
    }

    private static void refreshHudSelectAllKeybind() {
        refreshHudEditorKeybind(
            hudSelectAllKeybind,
            registeredHudSelectAllKeybind,
            HudDesignSession::handleSelectAll);
    }

    private static void refreshHudLockKeybind() {
        refreshHudEditorKeybind(
            hudLockKeybind,
            registeredHudLockKeybind,
                HudDesignSession::handleLock);
    }

    private static void refreshHudUndoKeybind() {
        refreshHudEditorKeybind(
            hudUndoKeybind,
            registeredHudUndoKeybind,
            HudDesignSession::handleUndo,
            true);
    }

    private static void refreshHudRedoKeybind() {
        refreshHudEditorKeybind(
            hudRedoKeybind,
            registeredHudRedoKeybind,
            HudDesignSession::handleRedo);
    }

    private static void refreshHudRedoAltKeybind() {
        refreshHudEditorKeybind(
            hudRedoAltKeybind,
            registeredHudRedoAltKeybind,
            HudDesignSession::handleRedo);
    }

    private static void refreshHudShortcutsKeybind() {
        refreshHudEditorKeybind(
            hudShortcutsKeybind,
            registeredHudShortcutsKeybind,
            HudDesignSession::handleShortcuts);
    }

    private static void refreshHudShortcutsAltKeybind() {
        refreshHudEditorKeybind(
            hudShortcutsAltKeybind,
            registeredHudShortcutsAltKeybind,
            HudDesignSession::handleShortcuts);
    }

    /**
     * Called once after the first-launch message has been shown
     * <p>
     * Turns {@link #showFirstLaunchMessage} off and persists it until the user re-enables it from the menu
     */
    public static void markFirstLaunchShown() {
        if (!showFirstLaunchMessage) {
            return;
        }
        showFirstLaunchMessage = false;
        if (INSTANCE != null && INSTANCE.tree != null) {
            try {
                INSTANCE.getProperty("showFirstLaunchMessage").setAs(Boolean.FALSE);
            } catch (Exception ignored) {
            }
            INSTANCE.save();
        }
    }

    public static void markHudEditorTourSeen() {

        if (hudEditorTourSeen) {
            return;
        }
        hudEditorTourSeen = true;
        if (INSTANCE != null && INSTANCE.tree != null) {
            try {
                INSTANCE.getProperty("hudEditorTourSeen").setAs(Boolean.TRUE);
            } catch (Exception ignored) {
            }
            INSTANCE.save();
        }
    }
}
