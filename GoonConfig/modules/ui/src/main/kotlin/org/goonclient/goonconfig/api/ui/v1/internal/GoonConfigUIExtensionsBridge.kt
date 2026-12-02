package org.goonclient.goonconfig.api.ui.v1.internal

import org.goonclient.goonconfig.api.config.v1.Property
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import org.goonclient.goonconfig.api.ui.v1.InternalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
@InternalGoonConfigUiApi
public interface GoonConfigUIExtensionsBridge {
    public fun modOrder(): List<String>

    public fun replaceModOrder(ids: List<String>)

    public fun modSortModeId(): String

    public fun selectModSortMode(id: String)

    public fun refreshOption(property: Property<*>)
}

@ExperimentalGoonConfigUiApi
private val loadedExtensionsBridge: GoonConfigUIExtensionsBridge? by lazy {
    loadBridge(GoonConfigUIExtensionsBridge::class.java, "the mod order and option widgets cannot be changed")
}

@ExperimentalGoonConfigUiApi
internal fun extensionsBridge(): GoonConfigUIExtensionsBridge? = loadedExtensionsBridge
