package org.goonclient.betterscreens;

import net.minecraft.client.render.platform.GlStateManager;
import org.lwjgl.opengl.GL11;

public class ContainerOpacityHook {

    public static void beginTransparency() {
        float containerOpacity = BetterScreens.config.containerOpacity / 100F;
        if (containerOpacity == 1.0f) return;

        GlStateManager.enableBlend();
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color4f(1, 1, 1, containerOpacity);
    }

    public static void endTransparency() {
        if (BetterScreens.config.containerOpacity / 100F == 1.0F) return;

        GlStateManager.disableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.color4f(1, 1, 1, 1);
    }
}
