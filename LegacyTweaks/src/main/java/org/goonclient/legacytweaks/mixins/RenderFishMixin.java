package org.goonclient.legacytweaks.mixins;

import net.minecraft.client.render.entity.FishingBobberRenderer;
import net.minecraft.entity.FishingBobberEntity;
import org.goonclient.legacytweaks.LegacyTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingBobberRenderer.class)
public class RenderFishMixin {

    @Inject(method = "render(Lnet/minecraft/entity/FishingBobberEntity;DDDFF)V", at = @At("HEAD"), cancellable = true)
    public void patcher$cleanProjectiles(FishingBobberEntity entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        if (LegacyTweaks.config.cleanProjectiles && entity.ticks < 2) ci.cancel();
    }

}