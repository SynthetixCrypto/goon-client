package dev.microcontrollers.rendertweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.microcontrollers.rendertweaks.config.RenderTweaksConfig;
import net.minecraft.client.renderer.entity.LightningBoltRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightningBoltRenderer.class)
public class LightningBoltRendererMixin {
    @Inject(method = "quad", at = @At("HEAD"), cancellable = true)
    private static void cancelLightningRendering(CallbackInfo ci) {
        if (RenderTweaksConfig.enabled && (RenderTweaksConfig.disableLightning || RenderTweaksConfig.lightningColor.getAlpha() == 0)) ci.cancel();
    }

    @WrapOperation(method = "quad", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static VertexConsumer changeLightningColors(VertexConsumer instance, float r, float g, float b, float a, Operation<VertexConsumer> original) {
        if (!RenderTweaksConfig.enabled) return original.call(instance, r, g, b, a);
        var c = RenderTweaksConfig.lightningColor;
        return original.call(instance, c.getRed() / 255F, c.getGreen() / 255F, c.getBlue() / 255F, c.getAlpha() / 255F);
    }
}
