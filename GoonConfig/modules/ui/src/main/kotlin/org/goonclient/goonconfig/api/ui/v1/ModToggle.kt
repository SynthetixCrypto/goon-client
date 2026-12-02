package org.goonclient.goonconfig.api.ui.v1

@Deprecated(
    "Moved to the mod-toggles module",
    ReplaceWith("ModToggle", "org.goonclient.goonconfig.api.toggle.v1.ModToggle"),
)
public interface ModToggle : org.goonclient.goonconfig.api.toggle.v1.ModToggle {
    override fun needsSetup(): Boolean = false
}
