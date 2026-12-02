@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonplus.client.gui.wardrobe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.components.ControlSize
import org.goonclient.goonconfig.api.ui.v1.components.ControlStyle
import org.goonclient.goonconfig.api.ui.v1.components.ProgressBar
import org.goonclient.goonconfig.api.ui.v1.components.TextButton
import org.goonclient.goonconfig.api.ui.v1.theme.GoonConfigTheme
import org.goonclient.goonplus.client.cosmetics.CosmeticLoadProgress
import org.goonclient.goonconfig.api.ui.v1.components.Text

@Composable
internal fun CosmeticsLoadingScreen(
    state: CosmeticLoadProgress.Snapshot,
    onRetry: () -> Unit,
) {
    val failed = state.failure != null
    val outdatedRuntime = state.failure == CosmeticLoadProgress.OUTDATED_RUNTIME
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
    ) {
        Text(
            if (failed) "Couldn't load cosmetics" else "Loading cosmetics",
            color = GoonConfigTheme.current.textColor,
            style = GoonConfigTheme.current.typography.body.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
            textAlign = TextAlign.Center,
        )
        Text(
            when {
                outdatedRuntime -> "GoonPlus needs a newer Fabric Language Kotlin. Update it and restart the game."
                failed -> "GoonPlus couldn't reach its servers (${state.failure}). Check your connection and try again."
                else -> state.label
            },
            modifier = Modifier.width(360.dp),
            color = GoonConfigTheme.current.textColorSecondary,
            style = GoonConfigTheme.current.typography.small,
            textAlign = TextAlign.Center,
        )
        if (failed) {
            if (!outdatedRuntime) {
                Spacer(Modifier.height(2.dp))
                TextButton("Retry", "refresh", onRetry, style = ControlStyle.Primary, sound = null)
            }
        } else {
            ProgressBar(state.fraction, Modifier.width(360.dp), ControlSize.Large)
        }
    }
}
