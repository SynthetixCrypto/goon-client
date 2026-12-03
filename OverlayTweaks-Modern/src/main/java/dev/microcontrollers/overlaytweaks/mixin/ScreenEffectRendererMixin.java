package dev.microcontrollers.overlaytweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.microcontrollers.overlaytweaks.config.OverlayTweaksConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

import static net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE;

/*
  Fire overlay height code was taken from Easeify with permission from Wyvest
  Only changes to variables have been made
  https://github.com/Polyfrost/Easeify/blob/main/LICENSE
 */
@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
    @Inject(method = "submitWater", at = @At("HEAD"), cancellable = true)
    private static void cancelWaterOverlay(CallbackInfo ci) {
        if (OverlayTweaksConfig.enabled && OverlayTweaksConfig.removeWaterOverlay) ci.cancel();
    }

    @Inject(method = "submitFire", at = @At("HEAD"), cancellable = true)
    private static void cancelFireOverlay(CallbackInfo ci) {
        if (OverlayTweaksConfig.removeFireOverlay && Minecraft.getInstance().player != null && (Minecraft.getInstance().player.isCreative() || Minecraft.getInstance().player.hasEffect(FIRE_RESISTANCE))) {
            ci.cancel();
        }
    }

    @WrapMethod(method = "submitFire")
    private static void modifyFireOverlay(PoseStack poseStack, @Coerce Object submitNodeCollector, @Coerce Object sprite, Operation<Void> original) {
        if (!OverlayTweaksConfig.enabled) {
            original.call(poseStack, submitNodeCollector, sprite);
            return;
        }

        poseStack.pushPose();
        poseStack.translate(0, OverlayTweaksConfig.fireOverlayHeight, 0);
        original.call(poseStack, submitNodeCollector, sprite);
        poseStack.popPose();
    }

    //? if >= 26.2 {
    @ModifyArg(method = "buildFireQuad", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;buildSpriteQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;FFFFFI)V"))
    private static int enableFireOverlayOpacity(int color) {
        if (!OverlayTweaksConfig.enabled) return color;
        return ARGB.colorFromFloat(OverlayTweaksConfig.fireOverlayOpacity / 100F, ARGB.red(color) / 255F, ARGB.green(color) / 255F, ARGB.blue(color) / 255F);
    }
    //?} else {
    /*@ModifyArg(method = "submitFire", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"), index = 3)
    private static float enableFireOverlayOpacity(float opacity) {
        return OverlayTweaksConfig.enabled ? OverlayTweaksConfig.fireOverlayOpacity / 100F : opacity;
    }
    *///?}

    //? if >= 26.2 {
    //~ if 26.2 'Lnet/minecraft/client/renderer/ScreenEffectRenderer;buildQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;FFFFFFFFFI)V' -> 'Lnet/minecraft/client/renderer/ScreenEffectRenderer;buildSpriteQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;FFFFFI)V'
    @ModifyArg(method = "lambda$submitBlockSprite$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;buildQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;FFFFFFFFFI)V"))
    private static int changeSuffocationOverlayColor(int color) {
        if (!OverlayTweaksConfig.enabled) return color;
        return ARGB.colorFromFloat(ARGB.alpha(color), OverlayTweaksConfig.suffocationOverlayBrightness / 100F, OverlayTweaksConfig.suffocationOverlayBrightness / 100F, OverlayTweaksConfig.suffocationOverlayBrightness / 100F);
    }
    //?} else {
    /*@WrapOperation(method = "renderTex", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"))
    private static int changeSuffocationOverlayColor(float alpha, float red, float green, float blue, Operation<Integer> original) {
        if (!OverlayTweaksConfig.enabled) return original.call(alpha, red, green, blue);
        return original.call(alpha, OverlayTweaksConfig.suffocationOverlayBrightness / 100F, OverlayTweaksConfig.suffocationOverlayBrightness / 100F, OverlayTweaksConfig.suffocationOverlayBrightness / 100F);
    }
    *///?}
}
