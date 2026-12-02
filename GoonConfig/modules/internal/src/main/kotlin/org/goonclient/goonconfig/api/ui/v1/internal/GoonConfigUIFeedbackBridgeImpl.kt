package org.goonclient.goonconfig.api.ui.v1.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.goonclient.goonconfig.internal.ui.components.NotificationsCenter as InternalNotificationsCenter

class GoonConfigUIFeedbackBridgeImpl : GoonConfigUIFeedbackBridge {
    @Composable
    override fun NotificationsCenter(modifier: Modifier) {
        Box(modifier) { InternalNotificationsCenter() }
    }
}
