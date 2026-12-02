package org.goonclient.goonconfig.api.ui.v1.page

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.Snapshot
import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
public object GoonConfigPages {
    private val ID = Regex("[a-z0-9_.-]+:[a-z0-9_./-]+")

    private val lock = Any()

    private val pages = mutableStateListOf<GoonConfigPage>()

    @JvmStatic
    public fun register(page: GoonConfigPage) {
        synchronized(lock) {
            require(pages.none { it.id == page.id }) { "A page with id ${page.id} is already registered" }
            Snapshot.withMutableSnapshot { pages.add(page) }
        }
    }

    @JvmStatic
    public fun registerIfAbsent(page: GoonConfigPage): Boolean = synchronized(lock) {
        if (pages.any { it.id == page.id }) return@synchronized false
        Snapshot.withMutableSnapshot { pages.add(page) }
        true
    }

    @JvmStatic
    public fun unregister(id: String): Boolean = synchronized(lock) { Snapshot.withMutableSnapshot { pages.removeAll { it.id == id } } }

    @JvmStatic
    public fun all(): List<GoonConfigPage> =
        pages.toList().sortedWith(compareBy<GoonConfigPage>({ it.group.order }, { it.group.id }, { it.order }))

    @JvmStatic
    public fun byId(id: String): GoonConfigPage? = pages.toList().firstOrNull { it.id == id }

    @JvmStatic
    public fun modConfig(modId: String): ModConfigTarget = ModConfigTarget(modId, null)

    @JvmStatic
    public fun modConfig(modId: String, category: String?): ModConfigTarget = ModConfigTarget(modId, category)

    internal fun requireNamespacedId(id: String) {
        require(ID.matches(id)) { "Id $id must be namespaced like \"mymod:page\" using lowercase letters, digits and _ . - /" }
    }
}
