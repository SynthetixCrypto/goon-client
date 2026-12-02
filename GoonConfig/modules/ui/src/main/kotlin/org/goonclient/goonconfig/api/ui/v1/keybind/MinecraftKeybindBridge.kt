package org.goonclient.goonconfig.api.ui.v1.keybind

/**
 * Platform bridge that mirrors [GoonConfigKeybind]s into Minecraft's native Controls menu
 */
public interface MinecraftKeybindBridge {
    /**
     * Register or refresh the vanilla mapping mirroring [bind]
     *
     * Called when a keybind is registered with the manager
     */
    public fun register(bind: GoonConfigKeybind)

    /** Remove the vanilla mapping mirroring [bind] if any */
    public fun unregister(bind: GoonConfigKeybind)

    /**
     * Push [bind]'s current keys/modifiers onto its vanilla mapping
     *
     * Called when GoonConfig changes a keybind (such as a rebind in the GoonConfig settings UI) so the
     * Controls menu reflects the new value
     */
    public fun sync(bind: GoonConfigKeybind)
}
