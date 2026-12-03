package org.goonclient.goonconfig.internal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.goonclient.goonconfig.api.config.v1.Config
import org.goonclient.goonconfig.api.hud.v1.HudManager
import org.goonclient.goonconfig.api.toggle.v1.ModToggle
import org.goonclient.goonconfig.api.ui.v1.ModToggles
import org.goonclient.goonconfig.api.ui.v1.ReadOnlyModToggle
import org.goonclient.goonconfig.api.ui.v1.a11y.A11yRole
import org.goonclient.goonconfig.api.ui.v1.a11y.Motion
import org.goonclient.goonconfig.api.ui.v1.components.Card
import org.goonclient.goonconfig.api.ui.v1.components.ControlSize
import org.goonclient.goonconfig.api.ui.v1.components.EmptyState
import org.goonclient.goonconfig.api.ui.v1.components.IconButton
import org.goonclient.goonconfig.api.ui.v1.components.InteractionStateSource
import org.goonclient.goonconfig.api.ui.v1.components.ScrollContainer
import org.goonclient.goonconfig.api.ui.v1.components.TooltipBox
import org.goonclient.goonconfig.api.ui.v1.components.TooltipPlacement
import org.goonclient.goonconfig.api.ui.v1.components.contextMenu
import org.goonclient.goonconfig.api.ui.v1.components.goonConfigClickable
import org.goonclient.goonconfig.internal.ui.api.ConfigData
import org.goonclient.goonconfig.internal.ui.api.ConfigRegistry
import org.goonclient.goonconfig.internal.ui.api.ConfigSource
import org.goonclient.goonconfig.internal.ui.api.ModFavorites
import org.goonclient.goonconfig.internal.ui.api.ModHidden
import org.goonclient.goonconfig.internal.ui.api.ModOrder
import org.goonclient.goonconfig.internal.ui.api.ThirdPartyModCategories
import org.goonclient.goonconfig.internal.ui.api.modCardOrder
import org.goonclient.goonconfig.internal.ui.components.Icon
import org.goonclient.goonconfig.internal.ui.components.ModToggleFlips
import org.goonclient.goonconfig.internal.ui.components.StripTab
import org.goonclient.goonconfig.internal.ui.components.TabStrip
import org.goonclient.goonconfig.internal.ui.components.Text
import org.goonclient.goonconfig.internal.ui.components.asRenderText
import org.goonclient.goonconfig.internal.ui.components.canRenderIcon
import org.goonclient.goonconfig.internal.ui.components.rememberInteractionSource
import org.goonclient.goonconfig.internal.ui.components.rememberModEnabled
import org.goonclient.goonconfig.internal.ui.components.scrollFade
import org.goonclient.goonconfig.internal.ui.components.translated
import org.goonclient.goonconfig.internal.ui.search.searchMatches
import org.goonclient.goonconfig.internal.ui.shell.LocalShell
import org.goonclient.goonconfig.internal.ui.shell.PageGutter
import org.goonclient.goonconfig.internal.ui.shell.pageSearchQuery
import org.goonclient.goonconfig.internal.ui.shell.rememberRestorableLazyGridState
import org.goonclient.goonconfig.internal.ui.themes.LocalTheme

/**
 * The menu's landing page: every module that can be switched on and off, as a grid of tiles with one big
 * enabled/disabled button each
 *
 * Goon Client's own modules come first and other mods' toggles after them, under their own headings
 *
 * Mods that only carry settings, hiding, favorites and ordering live on the mod manager page ([Mods])
 */
@Composable
fun Modules() {
    var activeCategory by remember { mutableStateOf(ModCategory.All) }
    val registryRevision = ConfigRegistry.revision
    val hudRevision = HudManager.revision
    val categoryRevision = ThirdPartyModCategories.revision
    val favoriteRevision = ModFavorites.revision
    val hiddenRevision = ModHidden.revision
    val toggleRevision = ModToggles.revision

    val modules = remember(registryRevision, hudRevision, categoryRevision, favoriteRevision, hiddenRevision, toggleRevision) {
        ConfigRegistry.modCardConfigs.filter { !ModHidden.isHidden(it.id) && it.toggle != null }
    }
    val categories = remember(modules) {
        ModuleCategories.associateWith { category -> modules.count(category::holds) }
    }
    // a category emptied by flipping or hiding its last module falls back to all of them
    val category = activeCategory.takeIf { it == ModCategory.All || categories[it] != 0 } ?: ModCategory.All

    // what each tile last showed, so the count in the header follows flips made anywhere
    val enabledStates = remember { mutableStateMapOf<String, Boolean>() }
    LaunchedEffect(modules) {
        while (true) {
            for (module in modules) {
                val on = runCatching { module.toggle?.isEnabled() }.getOrNull() ?: continue
                if (enabledStates[module.id] != on) enabledStates[module.id] = on
            }
            delay(ENABLED_COUNT_POLL_MS)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(19.dp)) {
        val tabs = ModuleCategories
            .filter { it == ModCategory.All || it == category || categories.getValue(it) > 0 }
            .map { StripTab(it, it.label, categories.getValue(it)) }
        val shown = modules.filter(category::holds)
        val enabledCount = shown.count { enabledStates[it.id] == true }
        TabStrip(
            tabs,
            category,
            { activeCategory = it },
            Modifier.padding(horizontal = PageGutter),
            trailing = { EnabledSummary(enabledCount, shown.size) },
        )
        ModulesGrid(shown, enabledStates)
    }
}

/** The categories a module can be filtered by, hidden mods never being modules */
private val ModuleCategories = ModCategory.entries.filter { !it.hiddenOnly }

@Composable
private fun EnabledSummary(enabled: Int, total: Int) {
    val theme = LocalTheme.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(7.dp).background(if (enabled > 0) theme.success else theme.textColorSecondary, theme.circleShape))
        Text(
            translated("goonconfig.modules.enabled_count", "%s of %s on", enabled, total),
            color = theme.textColorSecondary,
            fontSize = 12.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun ColumnScope.ModulesGrid(modules: List<ConfigData>, enabledStates: MutableMap<String, Boolean>) {
    val query = pageSearchQuery().trim()
    val orderRevision = ModOrder.revision
    val sorted = remember(modules, query, orderRevision) {
        modules.filter { query.isEmpty() || it.matchesModuleFilter(query) }.sortedWith(modCardOrder())
    }

    if (sorted.isEmpty()) {
        Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
            if (query.isNotEmpty()) {
                EmptyState(translated("goonconfig.modules.empty.filter", "No modules match \"%s\"", query), icon = "filter")
            } else {
                EmptyState(
                    translated("goonconfig.modules.empty", "No modules here"),
                    icon = "grid",
                    text = translated("goonconfig.modules.empty.text", "Mods that only have settings are in the mod manager."),
                )
            }
        }
        return
    }

    val (client, mods) = remember(sorted) { sorted.partition { it.clientModule } }
    // headings only when both kinds are on screen, a page of one kind needs no label
    val split = client.isNotEmpty() && mods.isNotEmpty()
    val clientTitle = translated("goonconfig.modules.section.client", "Goon Client")
    val modsTitle = translated("goonconfig.modules.section.mods", "Mods")

    val gridState = rememberRestorableLazyGridState("modules")
    ScrollContainer(
        gridState,
        gutter = PageGutter,
        modifier = Modifier.weight(1f).clipToBounds(),
    ) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(MODULE_COLUMNS),
            verticalArrangement = Arrangement.spacedBy(ModuleGap),
            horizontalArrangement = Arrangement.spacedBy(ModuleGap),
            contentPadding = PaddingValues(start = PageGutter, end = PageGutter, bottom = ModuleGap),
            modifier = Modifier.fillMaxSize().scrollFade(gridState),
        ) {
            moduleSection(clientTitle.takeIf { split }, client, enabledStates)
            moduleSection(modsTitle.takeIf { split }, mods, enabledStates)
        }
    }
}

private fun LazyGridScope.moduleSection(title: String?, modules: List<ConfigData>, enabledStates: MutableMap<String, Boolean>) {
    if (modules.isEmpty()) return
    if (title != null) {
        item(key = "section:$title", span = { GridItemSpan(maxLineSpan) }, contentType = "section") {
            ModuleSectionHeader(title, modules.size, Modifier.animateItem(placementSpec = Motion.itemPlacementSpec()))
        }
    }
    items(modules, key = { it.id }) { module ->
        ModuleTile(
            module,
            Modifier.animateItem(placementSpec = Motion.itemPlacementSpec()),
            onShown = { enabledStates[module.id] = it },
        )
    }
}

@Composable
private fun ModuleSectionHeader(title: String, count: Int, modifier: Modifier = Modifier) {
    val theme = LocalTheme.current
    Row(
        modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title.uppercase(), color = theme.textColorSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(count.toString(), color = theme.textColorSecondary.copy(alpha = 0.6f), fontSize = 12.sp, maxLines = 1)
    }
}

private fun ConfigData.matchesModuleFilter(query: String): Boolean =
    listOfNotNull(title.asRenderText(), id, description).any { searchMatches(it, query, 0) }

private fun ConfigData.hasSettings(): Boolean = onOpen != null || source == ConfigSource.OC

@Composable
private fun ModuleTile(module: ConfigData, modifier: Modifier = Modifier, onShown: (Boolean) -> Unit) {
    val theme = LocalTheme.current
    val navigation = LocalShell.current.navigation
    val cardInteractions = remember { InteractionStateSource() }

    val toggleRevision = ModToggles.revision
    val toggle = remember(module, toggleRevision) { module.toggle }
    var enabled by rememberModEnabled(toggle)
    LaunchedEffect(module.id, enabled) { onShown(enabled) }
    if (toggle is ReadOnlyModToggle) {
        LaunchedEffect(toggle) {
            while (true) {
                enabled = toggle.isEnabled()
                delay(ENABLED_COUNT_POLL_MS)
            }
        }
    }

    val settings = module.hasSettings()
    val open = { openModCard(module, navigation) }
    val title = remember(module.title) { module.title.asRenderText() }
    val dim by Motion.animateFloatAsState(if (enabled) 1f else DisabledContentAlpha)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(ModuleTileHeight)
            .focusProperties { canFocus = false }
            .contextMenu { modCardMenu(module, navigation) },
        onClick = if (settings) open else null,
        label = title,
        interactionSource = cardInteractions,
    ) {
        Column(Modifier.fillMaxSize().padding(ModuleTilePadding)) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.alpha(dim),
                ) {
                    ModuleIcon(module)
                    Text(
                        module.title,
                        color = theme.textColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            ModuleToggleButton(
                module,
                toggle,
                enabled,
                onFlip = { enabled = it },
                openSettings = open,
            )
        }

        if (settings) {
            val hovered = cardInteractions.hovered
            val gearAlpha by Motion.animateFloatAsState(if (hovered) 1f else GearRestAlpha)
            IconButton(
                "settings",
                translated("goonconfig.mods.menu.open", "Open settings"),
                open,
                Modifier.align(Alignment.TopEnd).padding(6.dp).alpha(gearAlpha).focusProperties { canFocus = false },
                size = ControlSize.Compact,
                tooltipPlacement = TooltipPlacement.AboveCenter,
            )
        }
    }
}

@Composable
private fun ModuleIcon(module: ConfigData) {
    val theme = LocalTheme.current
    val icon = remember(module.icon, module.category) {
        module.icon?.takeIf(::canRenderIcon)
            ?: if (module.category == Config.Category.HUD) "hud" else "default_mod"
    }
    Icon(icon, color = theme.textColor, modifier = Modifier.size(ModuleIconSize))
}

/**
 * The tile's one big button: green and reading "Enabled" while the module runs, red and reading "Disabled" while
 * it does not
 */
@Composable
private fun ModuleToggleButton(
    module: ConfigData,
    toggle: ModToggle?,
    enabled: Boolean,
    onFlip: (Boolean) -> Unit,
    openSettings: () -> Unit,
) {
    val theme = LocalTheme.current
    val locked = toggle is ReadOnlyModToggle
    val interactions = rememberInteractionSource()
    val hovered by interactions.collectIsHoveredAsState()
    val shape = theme.buttonShape

    val base = if (enabled) theme.success else theme.error
    val fill by Motion.animateColorAsState(
        when {
            enabled -> base.copy(alpha = if (hovered && !locked) 1f else 0.88f)
            else -> base.copy(alpha = if (hovered && !locked) 0.28f else 0.16f)
        }
    )
    val outline by Motion.animateColorAsState(base.copy(alpha = if (enabled) 0f else 0.45f))
    val label by Motion.animateColorAsState(if (enabled) theme.onSuccess else base)

    val title = module.title.asRenderText()
    val text = if (enabled) translated("goonconfig.modules.enabled", "Enabled") else translated("goonconfig.modules.disabled", "Disabled")
    val button = Modifier
        .fillMaxWidth()
        .height(ModuleButtonHeight)
        .clip(shape)
        .background(fill)
        .border(1.dp, outline, shape)
        .then(
            if (toggle != null && !locked) {
                Modifier
                    .focusProperties { canFocus = false }
                    .goonConfigClickable(
                        title,
                        {
                            if (!enabled && toggle.needsSetup()) {
                                openSettings()
                            } else {
                                toggle.setEnabled(!enabled)
                                onFlip(toggle.isEnabled())
                                ModToggleFlips.count++
                            }
                        },
                        role = A11yRole.Switch,
                        checked = enabled,
                        indication = false,
                        interactionSource = interactions,
                    )
            } else {
                Modifier
            },
        )

    val content: @Composable () -> Unit = {
        Box(button, contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (locked) Icon("lock", color = label, modifier = Modifier.size(12.dp))
                Text(
                    text.uppercase(),
                    color = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }

    if (toggle is ReadOnlyModToggle) {
        TooltipBox(
            toggle.lockedReason?.takeIf { it.isNotBlank() }
                ?: translated("goonconfig.mods.toggle.locked", "This mod is switched on and off somewhere else."),
            placement = TooltipPlacement.AboveCenter,
        ) { content() }
    } else {
        content()
    }
}

private const val MODULE_COLUMNS = 5
private const val ENABLED_COUNT_POLL_MS = 250L
private const val DisabledContentAlpha = 0.55f
private const val GearRestAlpha = 0.45f

private val ModuleGap = 14.dp
private val ModuleTileHeight = 156.dp
private val ModuleTilePadding = 10.dp
private val ModuleIconSize = 40.dp
private val ModuleButtonHeight = 32.dp
