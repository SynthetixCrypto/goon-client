package org.goonclient.legacytweaks.mixins;

import net.minecraft.client.render.GameRenderer;
import org.goonclient.legacytweaks.LegacyTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(GameRenderer.class)
public class EntityRendererMixin {

    @ModifyArg(method = "setupCamera", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;scalef(FFF)V"), index = 0)
    private float level(float value) {
        return 1 + (value - 1) * LegacyTweaks.config.distortionEffect / 100f;
    }

}
