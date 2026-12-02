package org.goonclient.flashbacklegacy.shim.net.fabricmc.fabric.api.client.rendering.v1.hud;

import org.goonclient.flashbacklegacy.shim.net.minecraft.client.DeltaTracker;
import org.goonclient.flashbacklegacy.shim.net.minecraft.client.gui.GuiGraphicsExtractor;

@FunctionalInterface
public interface HudElement {
    void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);
}
