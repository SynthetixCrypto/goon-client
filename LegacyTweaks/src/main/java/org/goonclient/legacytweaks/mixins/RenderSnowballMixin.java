package org.goonclient.legacytweaks.mixins;

import net.minecraft.client.render.entity.ItemSpriteRenderer;
import net.minecraft.entity.Entity;
import org.goonclient.legacytweaks.LegacyTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemSpriteRenderer.class)
public class RenderSnowballMixin<T extends Entity> {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void patcher$cleanProjectiles(T entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        if (LegacyTweaks.config.cleanProjectiles && entity.ticks < 2) ci.cancel();
    }

}
