package org.goonclient.rendertweaks.mixins;

import net.minecraft.client.render.entity.LightningBoltRenderer;
import org.goonclient.rendertweaks.RenderTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightningBoltRenderer.class)
public class RenderLightningBoltMixin {
    @Inject(method = "render(Lnet/minecraft/entity/global/LightningBoltEntity;DDDFF)V", at = @At("HEAD"), cancellable = true)
    private void patcher$cancelLightningBoltRender(CallbackInfo ci) {
        if (RenderTweaks.config.disableLightning) ci.cancel();
    }
}
