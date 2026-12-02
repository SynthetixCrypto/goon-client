@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui.wardrobe

import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.a11y.A11yRole
import org.goonclient.goonconfig.api.ui.v1.components.Icon
import org.goonclient.goonconfig.api.ui.v1.components.Switch
import org.goonclient.goonconfig.api.ui.v1.components.Text
import org.goonclient.goonconfig.api.ui.v1.components.TooltipBox
import org.goonclient.goonconfig.api.ui.v1.components.TooltipPlacement
import org.goonclient.goonconfig.api.ui.v1.components.goonConfigClickable
import org.goonclient.goonconfig.api.ui.v1.components.rememberHoverState
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme
import org.goonclient.goonplus.client.GoonPlusCosmeticsConfig
import org.goonclient.goonplus.client.cosmetics.CapeResolver

@Composable
internal fun CapeGroupHeading(title: String, note: String, forceToggle: Boolean) {
    val theme = GoonConfigTheme.current
    Row(
        modifier = Modifier.fillMaxWidth().height(28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title, Modifier, theme.textColor, theme.typography.label)
        InfoTip(note)
        Spacer(Modifier.weight(1f))
        if (forceToggle) ForceCapesToggle()
    }
}

@Composable
internal fun ForceCapesToggle() {
    var forced by remember { mutableStateOf(GoonPlusCosmeticsConfig.forceGoonPlusCapes) }
    val modName = CapeResolver.localOverrideModName
    val theme = GoonConfigTheme.current
    val toggle = {
        forced = !forced
        GoonPlusCosmeticsConfig.forceGoonPlusCapes = forced
        GoonPlusCosmeticsConfig.save()
    }
    val label = if (modName != null) "Show over $modName" else "Show over other mods"
    val hover = rememberHoverState()
    TooltipBox(
        text = if (modName != null) {
            "$modName sets your cape. Turn this on to show your GoonPlus cape instead, or your Minecraft cape if you have none."
        } else {
            "When another mod sets your cape, its cape is shown. Turn this on to show your GoonPlus cape instead, or your Minecraft cape if you have none."
        },
        placement = TooltipPlacement.AboveStart,
    ) {
        Row(
            modifier = Modifier
                .hoverable(hover.interactionSource)
                .goonConfigClickable(label, toggle, role = A11yRole.Switch, checked = forced, indication = false, interactionSource = hover.interactionSource),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(label, Modifier.widthIn(max = 220.dp), if (hover.hovered) theme.textColor else theme.textColorSecondary, theme.typography.small, 1, TextOverflow.Ellipsis)
            Switch(
                forced,
                { toggle() },
                Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {},
                stateLabel = true,
            )
        }
    }
}

@Composable
private fun InfoTip(text: String) {
    val theme = GoonConfigTheme.current
    TooltipBox(text, Modifier.size(16.dp), TooltipPlacement.AboveStart) {
        Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
            Icon(name = "info", contentDescription = null, modifier = Modifier.size(14.dp), tint = theme.textColorSecondary)
        }
    }
}

@Composable
internal fun CapeSectionNote(text: String) {
    val shape = GoonConfigTheme.shape(16.dp)
    Box(
        modifier = Modifier.fillMaxWidth().height(57.dp)
            .clip(shape)
            .border(1.dp, GoonConfigTheme.current.borderColor, shape)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text, color = GoonConfigTheme.current.textColorSecondary, style = GoonConfigTheme.current.typography.small)
    }
}
