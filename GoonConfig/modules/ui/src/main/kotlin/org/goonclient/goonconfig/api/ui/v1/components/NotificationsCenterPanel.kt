@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonconfig.api.ui.v1.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.internal.feedbackBridge

@ExperimentalGoonConfigUiApi
@Composable
public fun NotificationsCenterPanel(modifier: Modifier = Modifier) {
    feedbackBridge()?.NotificationsCenter(modifier)
}
