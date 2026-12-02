@file:OptIn(ExperimentalGoonConfigUiApi::class)
@file:JvmName("HudPreview")

package org.goonclient.goonconfig.api.hud.v1

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi
import java.util.IdentityHashMap

private object HeldPreviews {
    private val held = IdentityHashMap<Hud, HashMap<String, Any?>>()
    private var session = Int.MIN_VALUE

    @Suppress("UNCHECKED_CAST")
    fun <T> hold(hud: Hud, key: String, live: () -> T?): T? = synchronized(this) {
        val current = HudManager.previewSession
        if (session != current) {
            held.clear()
            session = current
        }
        val values = held.getOrPut(hud) { HashMap() }
        if (key !in values) {
            values[key] = try {
                live()
            } catch (e: Throwable) {
                if (e is VirtualMachineError) throw e
                null
            }
        }
        values[key] as T?
    }
}

@ExperimentalGoonConfigUiApi
public fun <T> Hud.previewValue(key: String, live: () -> T?, demo: T): T? {
    if (!HudManager.isPreviewing(this)) return if (isReal) live() else live() ?: demo
    return HeldPreviews.hold(this, key, live) ?: demo
}
