package org.goonclient.goonconfig.api.ui.v1.internal

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.InternalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
public interface GoonConfigUIFeedbackBridge {
    @Composable
    public fun NotificationsCenter(modifier: Modifier)
}

@ExperimentalGoonConfigUiApi
private val loadedFeedbackBridge: GoonConfigUIFeedbackBridge? by lazy {
    loadBridge(GoonConfigUIFeedbackBridge::class.java, "the notification centre panel stays empty")
}

@ExperimentalGoonConfigUiApi
internal fun feedbackBridge(): GoonConfigUIFeedbackBridge? = loadedFeedbackBridge
