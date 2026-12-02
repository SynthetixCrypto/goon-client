@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui.screens.packs

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.goonclient.goonconfig.api.ui.v1.components.Badge
import org.goonclient.goonconfig.api.ui.v1.components.BadgeTone
import org.goonclient.goonconfig.api.ui.v1.components.IconButton
import org.goonclient.goonconfig.api.ui.v1.components.ScrollContainer
import org.goonclient.goonconfig.api.ui.v1.components.SearchField
import org.goonclient.goonconfig.api.ui.v1.components.Text
import org.goonclient.goonconfig.api.ui.v1.components.TextButton
import org.goonclient.goonconfig.api.ui.v1.components.TooltipBox
import org.goonclient.goonconfig.api.ui.v1.components.TooltipPlacement
import org.goonclient.goonconfig.api.ui.v1.components.rememberReorderState
import org.goonclient.goonconfig.api.ui.v1.components.reorderItem
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme
import org.goonclient.goonplus.client.gui.SOCIAL_ASSETS
import org.goonclient.goonplus.client.gui.ThemedIcon
import org.goonclient.goonplus.client.gui.lobbyshell.card
import org.goonclient.goonplus.client.gui.screens.settings.SettingsPageHeader
import org.goonclient.goonplus.client.gui.screens.world.ConfirmDialog
import org.goonclient.goonplus.client.gui.screens.world.DialogSpec
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

private val IconSize = 36.dp
private val RowMinHeight = 52.dp
private const val TICK_MILLIS = 50L

@Composable
internal fun PackHeader(title: String, subtitle: String) {
    SettingsPageHeader(title, subtitle)
}

