/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2026 Polyfrost.
 *   <https://polyfrost.org> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.org/legal/oneconfig/additional-terms>
 */

package org.goonclient.goonconfig.api.notifications.v1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.goonclient.compose.render.GoonColor
import org.jetbrains.annotations.ApiStatus

public object NotificationTheme {
    public var background: GoonColor by mutableStateOf(GoonColor.hex("#192126").withAlpha(0.85f))
        private set
    public var border: GoonColor by mutableStateOf(GoonColor.hex("#FFFFFF").withAlpha(0.05f))
        private set
    public var textPrimary: GoonColor by mutableStateOf(GoonColor.hex("#DFEAFF"))
        private set
    public var textSecondary: GoonColor by mutableStateOf(GoonColor.hex("#78828F"))
        private set
    public var accent: GoonColor by mutableStateOf(GoonColor.hex("#2B4BFF"))
        private set
    public var success: GoonColor by mutableStateOf(GoonColor.hex("#3CAF77"))
        private set
    public var error: GoonColor by mutableStateOf(GoonColor.hex("#E35B5B"))
        private set

    @get:ApiStatus.Experimental
    public var warning: GoonColor by mutableStateOf(GoonColor.hex("#FFAB1D"))
        private set

    @get:ApiStatus.Experimental
    public var info: GoonColor by mutableStateOf(GoonColor.hex("#5B9BE3"))
        private set

    @get:ApiStatus.Experimental
    public var onSuccess: GoonColor by mutableStateOf(GoonColor.hex("#FFFFFF"))
        private set

    @get:ApiStatus.Experimental
    public var onError: GoonColor by mutableStateOf(GoonColor.hex("#FFFFFF"))
        private set

    @get:ApiStatus.Experimental
    public var onWarning: GoonColor by mutableStateOf(GoonColor.hex("#000000"))
        private set

    @get:ApiStatus.Experimental
    public var onInfo: GoonColor by mutableStateOf(GoonColor.hex("#000000"))
        private set

    public var subtleButton: GoonColor by mutableStateOf(GoonColor.hex("#FFFFFF").withAlpha(0.08f))
        private set

    public var actionPrimaryText: GoonColor by mutableStateOf(GoonColor.hex("#FFFFFF").withAlpha(0.9f))
        private set

    public var actionSubtleText: GoonColor by mutableStateOf(GoonColor.hex("#FFFFFF").withAlpha(0.9f))
        private set

    public var fontTitle: String? by mutableStateOf<String?>("poppins-medium")
        private set

    public var fontBody: String? by mutableStateOf<String?>(null)
        private set

    public var radiusCard: Float by mutableStateOf(12f)
        private set

    public var radiusButton: Float by mutableStateOf(4f)
        private set

    public var radiusProgress: Float by mutableStateOf(3f)
        private set

    public var iconFolder: String? by mutableStateOf<String?>(null)
        private set

    public fun accentFor(type: NotificationType): GoonColor = when (type) {
        NotificationType.INFO -> textPrimary
        NotificationType.SUCCESS -> success
        NotificationType.ERROR -> error
        NotificationType.PROGRESS -> accent
        NotificationType.WARNING -> warning
    }

    @ApiStatus.Experimental
    public fun actionFillFor(type: NotificationType): GoonColor = when (type) {
        NotificationType.SUCCESS -> success
        NotificationType.ERROR -> error
        NotificationType.WARNING -> warning
        else -> accent
    }

    @ApiStatus.Experimental
    public fun onActionFillFor(type: NotificationType): GoonColor = when (type) {
        NotificationType.SUCCESS -> onSuccess
        NotificationType.ERROR -> onError
        NotificationType.WARNING -> onWarning
        else -> actionPrimaryText
    }

    @ApiStatus.Internal
    public fun set(
        background: GoonColor = this.background,
        border: GoonColor = this.border,
        textPrimary: GoonColor = this.textPrimary,
        textSecondary: GoonColor = this.textSecondary,
        accent: GoonColor = this.accent,
        subtleButton: GoonColor = this.subtleButton,
        actionPrimaryText: GoonColor = this.actionPrimaryText,
        actionSubtleText: GoonColor = this.actionSubtleText,
        fontTitle: String? = this.fontTitle,
        fontBody: String? = this.fontBody,
        radiusCard: Float = this.radiusCard,
        radiusButton: Float = this.radiusButton,
        radiusProgress: Float = this.radiusProgress,
        success: GoonColor = this.success,
        error: GoonColor = this.error,
        warning: GoonColor = this.warning,
        info: GoonColor = this.info,
        onSuccess: GoonColor = this.onSuccess,
        onError: GoonColor = this.onError,
        onWarning: GoonColor = this.onWarning,
        onInfo: GoonColor = this.onInfo,
    ) {
        this.background = background
        this.border = border
        this.textPrimary = textPrimary
        this.textSecondary = textSecondary
        this.accent = accent
        this.subtleButton = subtleButton
        this.actionPrimaryText = actionPrimaryText
        this.actionSubtleText = actionSubtleText
        this.fontTitle = fontTitle
        this.fontBody = fontBody
        this.radiusCard = radiusCard
        this.radiusButton = radiusButton
        this.radiusProgress = radiusProgress
        this.success = success
        this.error = error
        this.warning = warning
        this.info = info
        this.onSuccess = onSuccess
        this.onError = onError
        this.onWarning = onWarning
        this.onInfo = onInfo
    }

    @ApiStatus.Internal
    public fun useIconFolder(iconFolder: String?) {
        this.iconFolder = iconFolder
    }

    @get:ApiStatus.Experimental
    public var disabledAlpha: Float by mutableStateOf(0.5f)
        private set

    @get:ApiStatus.Experimental
    public var progressTrack: GoonColor? by mutableStateOf<GoonColor?>(null)
        private set

    @ApiStatus.Experimental
    public fun progressTrackColor(): GoonColor = progressTrack ?: accent.multiplyAlpha(0.5f)

    @ApiStatus.Internal
    public fun useProgressTrack(color: GoonColor?) {
        progressTrack = color
    }

    @ApiStatus.Internal
    public fun useDisabledAlpha(alpha: Float) {
        disabledAlpha = alpha
    }
}
