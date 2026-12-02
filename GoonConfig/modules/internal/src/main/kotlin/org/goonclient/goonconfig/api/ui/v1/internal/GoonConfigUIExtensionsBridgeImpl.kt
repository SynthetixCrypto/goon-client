package org.goonclient.goonconfig.api.ui.v1.internal

import org.goonclient.goonconfig.api.config.v1.Property
import org.goonclient.goonconfig.internal.ui.api.ModOrder
import org.goonclient.goonconfig.internal.ui.api.ModSortStore
import org.goonclient.goonconfig.internal.ui.components.settings.bumpResetEpoch

class GoonConfigUIExtensionsBridgeImpl : GoonConfigUIExtensionsBridge {
    override fun modOrder(): List<String> = ModOrder.current()

    override fun replaceModOrder(ids: List<String>) = ModOrder.replace(ids)

    override fun modSortModeId(): String = ModSortStore.selectedId

    override fun selectModSortMode(id: String) = ModSortStore.select(id)

    override fun refreshOption(property: Property<*>) = bumpResetEpoch(property)
}
