package org.goonclient.goonplus.client.features

import org.apache.logging.log4j.LogManager
import org.goonclient.goonconfig.api.ui.v1.ModCardType
import org.goonclient.goonconfig.api.ui.v1.ModCardTypes

object AdvancedModCards {
    private val logger = LogManager.getLogger("GoonPlus/AdvancedModCards")

    private const val PIVOT = "skyboxify"

    private val TYPE = ModCardType(
        id = "goonplus:advanced",
        title = "Advanced",
        icon = "settings",
        priority = 50,
        collapsedByDefault = true,
    )

    fun initialize() {
        val order = DefaultModOrder.bundledOrder()
        val pivot = order.indexOf(PIVOT)
        if (pivot < 0) {
            logger.warn("'{}' is missing from the bundled mod order, skipping the advanced group", PIVOT)
            return
        }

        val ids = order.drop(pivot)
        ModCardTypes.register(TYPE)
        ModCardTypes.assignAll(TYPE.id, *ids.toTypedArray())
        logger.info("Marked {} mods as advanced", ids.size)
    }
}
