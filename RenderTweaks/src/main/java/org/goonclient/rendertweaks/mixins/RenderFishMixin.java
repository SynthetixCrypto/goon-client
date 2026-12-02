package org.goonclient.rendertweaks.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.entity.FishingBobberRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import org.goonclient.rendertweaks.RenderTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FishingBobberRenderer.class)
public class RenderFishMixin {
    @ModifyExpressionValue(
        method = "render(Lnet/minecraft/entity/FishingBobberEntity;DDDFF)V",
        at = @At(value = "FIELD", target = "Lnet/minecraft/entity/FishingBobberEntity;thrower:Lnet/minecraft/entity/living/player/PlayerEntity;")
    )
    private PlayerEntity rendertweaks$cancelFishingHook(PlayerEntity original) {
        if (RenderTweaks.config.disableFishingLine) return null;
        return original;
    }
}
