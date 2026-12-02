package org.goonclient.goonconfig.internal.ui.api

import org.goonclient.goonconfig.api.ui.v1.ModCardTypes

object ModCardTypeCollapseStore : CollapseStore("mod-card-type-collapsed", "mod card types") {
    override fun defaultCollapsed(id: String) = ModCardTypes.byId(id)?.collapsedByDefault ?: false
}
