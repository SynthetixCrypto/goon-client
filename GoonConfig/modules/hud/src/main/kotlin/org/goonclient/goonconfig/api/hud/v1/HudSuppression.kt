@file:OptIn(ExperimentalGoonConfigUiApi::class)
@file:JvmName("HudSuppression")

package org.goonclient.goonconfig.api.hud.v1

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
public fun Hud.suppress(otherHudId: String, reason: String): AutoCloseable = HudManager.addSuppression(this, otherHudId, reason)
