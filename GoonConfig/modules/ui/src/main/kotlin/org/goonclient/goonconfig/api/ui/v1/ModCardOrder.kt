package org.goonclient.goonconfig.api.ui.v1

import org.goonclient.goonconfig.api.ui.v1.internal.extensionsBridge

@ExperimentalGoonConfigUiApi
public object ModCardOrder {
    @JvmStatic
    public fun current(): List<String> = extensionsBridge()?.modOrder() ?: emptyList()

    @JvmStatic
    public fun replace(ids: List<String>) {
        extensionsBridge()?.replaceModOrder(ids)
    }
}
