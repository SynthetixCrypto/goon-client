package org.goonclient.goonconfig.api.ui.v1

import org.goonclient.goonconfig.api.config.v1.Property
import org.goonclient.goonconfig.api.ui.v1.internal.extensionsBridge

@ExperimentalGoonConfigUiApi
public object OptionWidgets {
    @JvmStatic
    public fun refresh(property: Property<*>) {
        extensionsBridge()?.refreshOption(property)
    }
}
