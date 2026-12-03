package org.goonclient.goonconfig.internal.ui.themes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.goonclient.goonconfig.api.config.v1.ConfigManager
import org.goonclient.goonconfig.api.platform.v1.Platform
import org.goonclient.goonconfig.internal.ThemeConfig
import org.goonclient.goonconfig.internal.ui.api.settings.BuiltinVisualizers
import org.goonclient.goonconfig.internal.ui.screens.THEMES_ID
import org.goonclient.goonconfig.internal.ui.sound.UiSoundEvent
import org.goonclient.goonconfig.internal.ui.sound.UiSoundTheme
import org.goonclient.goonconfig.internal.ui.sound.UiSounds

object ThemeRegistry {
    internal val registry = mutableStateListOf<UITheme>()
    internal var activeTheme by mutableStateOf<UITheme?>(null)

    private const val DEFAULT_THEME_NAME = "Goon Dark"

    private const val CUSTOM_KEY_PREFIX = "custom:"

    private val renamedThemes = mapOf(
        // Names saved by older versions, before the frosted themes were renamed. The PolyGlass names are what those
        // versions actually wrote to disk, so they must survive any rebrand of this file
        "PolyGlass Dark" to "Goon Dark",
        "PolyGlass Light" to "Goon Light",
        "GoonGlass Dark" to "Goon Dark",
        "GoonGlass Light" to "Goon Light",
    )

    init {
        register(GoonFrostedDark)
        register(GoonFrostedLight)
        register(GoonGlassDark)
        register(GoonGlassLight)
        register(MinecraftDark)
        register(MinecraftLight)
        register(CatppuccinLatte)
        register(CatppuccinFrappe)
        register(CatppuccinMacchiato)
        register(CatppuccinMocha)
        register(NordDark)
        register(NordLight)

        CustomThemes.loadSpecs()
        CustomThemes.specs.forEach { register(it.toUITheme()) }

        activeTheme = GoonFrostedDark
        syncNotificationTheme(GoonFrostedDark)

        BuiltinVisualizers.register()

        ConfigManager.addProfileChangeListener {
            Platform.screen().runOnUiThread {
                loadFromConfig()
                UiSounds.syncAmbienceTheme()
            }
        }
    }

    fun init() {}

    fun register(theme: UITheme) {
        registry += theme
    }

    fun activate(theme: UITheme) {
        val previous = activeTheme
        activeTheme = theme
        ThemeConfig.activeTheme = theme.configKey
        syncNotificationTheme(theme)
        saveThemeToConfig()
        if (previous != null) {
            if (UiSoundTheme.resolve(previous) != UiSoundTheme.resolve(theme)) {
                UiSounds.onSoundThemeChanged()
            } else {
                UiSounds.play(UiSoundEvent.CLICK)
            }
        }
    }

    fun loadFromConfig() {
        updateAccent()
        val selected = selectedCustomId()
        val imports = CustomThemes.adoptProfileThemes(selected)
        try {
            val moved = imports.activate ?: selected?.let { imports.renamed[it] }
            if (moved != null) ThemeConfig.activeTheme = CUSTOM_KEY_PREFIX + moved
            val saved = if (ThemeConfig.goonfrostedRenameApplied) ThemeConfig.activeTheme else renamedThemes[ThemeConfig.activeTheme] ?: ThemeConfig.activeTheme
            val resolved = if (moved == null && selected != null && selected in imports.pending) null else resolve(saved)
            val theme = resolved ?: registry.find { !it.isCustom && it.name == DEFAULT_THEME_NAME }
            if (theme != null) {
                activeTheme = theme
                if (resolved != null || !saved.startsWith(CUSTOM_KEY_PREFIX)) ThemeConfig.activeTheme = theme.configKey
                syncNotificationTheme(theme)
            }
            if (moved != null) saveThemeToConfig()
            if (!ThemeConfig.goonfrostedRenameApplied && ConfigManager.active().exists(THEMES_ID)) {
                ThemeConfig.goonfrostedRenameApplied = true
                saveThemeToConfig()
            }
        } catch (_: Exception) {}
    }

    internal fun adoptPendingImports() {
        val selected = selectedCustomId()
        val imports = CustomThemes.adoptProfileThemes(selected)
        val target = imports.activate ?: selected?.let { imports.renamed[it] } ?: return
        resolve(CUSTOM_KEY_PREFIX + target)?.let(::activate)
    }

    private fun selectedCustomId(): String? =
        ThemeConfig.activeTheme.takeIf { it.startsWith(CUSTOM_KEY_PREFIX) }?.removePrefix(CUSTOM_KEY_PREFIX)

    internal fun upsertCustom(theme: UITheme) {
        val index = registry.indexOfFirst { it.previewImage == theme.previewImage }
        if (index >= 0) registry[index] = theme else registry += theme
        if (activeTheme?.previewImage == theme.previewImage) {
            activeTheme = theme
            syncNotificationTheme(theme)
            UiSounds.syncAmbienceTheme()
        }
    }

    internal fun removeCustom(themeId: String) {
        registry.removeAll { it.previewImage == themeId }
        if (activeTheme?.previewImage == themeId) {
            registry.find { !it.isCustom && it.name == DEFAULT_THEME_NAME }?.let(::activate)
        }
        UITheme.clearExtras(themeId)
        clearPalette(themeId)
    }

    private fun resolve(saved: String): UITheme? =
        if (saved.startsWith(CUSTOM_KEY_PREFIX)) {
            val themeId = "custom-" + saved.removePrefix(CUSTOM_KEY_PREFIX)
            registry.find { it.previewImage == themeId }
        } else {
            registry.find { !it.isCustom && it.name == saved }
        }

    private val UITheme.configKey: String
        get() = if (isCustom) CUSTOM_KEY_PREFIX + previewImage.removePrefix("custom-") else name

    private fun saveThemeToConfig() {
        try {
            ConfigManager.active().save(THEMES_ID)
        } catch (_: Exception) {}
    }
}
