package org.goonclient.goonconfig.api.ui.v1.keybind

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
public class ConfigKeybind internal constructor(
    public val keybind: GoonConfigKeybind,
    public val title: String,
    public val path: String,
    public val modId: String,
    public val modTitle: String,
) {
    override fun toString(): String = "ConfigKeybind(modId=$modId, path=$path)"
}
