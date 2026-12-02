@file:OptIn(ExperimentalGoonConfigUiApi::class)
@file:JvmName("VanillaKeybinds")

package org.goonclient.goonconfig.api.ui.v1.platform

import net.minecraft.client.KeyMapping
import org.goonclient.goonconfig.api.config.v1.Property
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindHelper
import org.goonclient.goonconfig.api.ui.v1.keybind.KeybindMetadata
import org.goonclient.goonconfig.api.ui.v1.keybind.GoonConfigKeybind
import org.goonclient.goonconfig.internal.ui.keybind.VanillaKeyMappingProperties

@ExperimentalGoonConfigUiApi
fun KeybindHelper.Companion.vanillaProperty(keyMapping: KeyMapping): Property<GoonConfigKeybind?> =
    VanillaKeyMappingProperties.propertyFor(keyMapping)
