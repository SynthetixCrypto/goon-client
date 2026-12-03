package dev.deftu.screencapper.gui

// Adapted from Modifier.controllerShortcut in OneConfig 1.10.0
// (Polyfrost, LGPL-3.0, api/ui/v1/components/ControllerSupport.kt).
// GoonConfig 1.9.5 doesn't have it yet; drop this file once it does.

import androidx.compose.ui.Modifier
import org.goonclient.compose.host.controller.ControllerButton
import org.goonclient.compose.host.controller.controllerAction
import org.goonclient.goonconfig.api.platform.v1.Platform

internal fun Modifier.controllerShortcut(
    button: ControllerButton,
    labelKey: String,
    fallback: String,
    enabled: Boolean = true,
    requireFocus: Boolean = true,
    onPress: () -> Unit,
): Modifier = controllerAction(button, controlString(labelKey, fallback), enabled, requireFocus, onPress)

private fun controlString(key: String, fallback: String): String =
    runCatching { Platform.i18n().translateString(key) }.getOrNull()?.takeIf { it.isNotBlank() && it != key } ?: fallback
