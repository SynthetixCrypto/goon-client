@file:OptIn(ExperimentalGoonConfigUiApi::class)

package org.goonclient.goonconfig.api.ui.v1

import org.goonclient.goonconfig.api.toggle.v1.ModToggle

@ExperimentalGoonConfigUiApi
public interface ReadOnlyModToggle : ModToggle {
    public val lockedReason: String?

    override fun setEnabled(enabled: Boolean) {}
}

internal class LambdaReadOnlyModToggle(
    private val enabled: () -> Boolean,
    private val reason: () -> String?,
) : ReadOnlyModToggle {
    override val lockedReason: String? get() = reason()

    override fun isEnabled(): Boolean = enabled()
}
