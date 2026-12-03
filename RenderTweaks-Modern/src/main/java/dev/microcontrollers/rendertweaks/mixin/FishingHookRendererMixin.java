package dev.microcontrollers.rendertweaks.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.microcontrollers.rendertweaks.config.RenderTweaksConfig;
import dev.microcontrollers.rendertweaks.hook.FishingHookRenderStateHook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHookRenderer.class)
public class FishingHookRendererMixin {
    @Shadow @Final private static Identifier TEXTURE_LOCATION;
    @Shadow @Mutable private static RenderType RENDER_TYPE = (RenderTweaksConfig.enabled && RenderTweaksConfig.fishingBobberColor.getAlphaF() != 1.0F) ? RenderTypes.entityTranslucent(TEXTURE_LOCATION) : RenderTypes.entityCutoutCull(TEXTURE_LOCATION);

    @Definition(id = "submitCustomGeometry", method = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V")
    @Definition(id = "RENDER_TYPE", field = "Lnet/minecraft/client/renderer/entity/FishingHookRenderer;RENDER_TYPE:Lnet/minecraft/client/renderer/rendertype/RenderType;")
    @Expression("?.submitCustomGeometry(?, RENDER_TYPE, ?)")
    @WrapWithCondition(method = "submit(Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static boolean cancelFishingBobberRendering(SubmitNodeCollector instance, PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
        return !RenderTweaksConfig.enabled || !(RenderTweaksConfig.disableFishingBobber || RenderTweaksConfig.fishingBobberColor.getAlpha() == 0);
    }

    @Definition(id = "submitCustomGeometry", method = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitCustomGeometry(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/SubmitNodeCollector$CustomGeometryRenderer;)V")
    @Definition(id = "lines", method = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;lines()Lnet/minecraft/client/renderer/rendertype/RenderType;")
    @Expression("?.submitCustomGeometry(?, lines(), ?)")
    @WrapWithCondition(method = "submit(Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static boolean cancelFishingLineRendering(SubmitNodeCollector instance, PoseStack poseStack, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer customGeometryRenderer) {
        return !RenderTweaksConfig.enabled || !(RenderTweaksConfig.disableFishingLine || RenderTweaksConfig.fishingLineColor.getAlpha() == 0);
    }

    @ModifyArg(method = "stringVertex", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(I)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static int changeFishingLineColor(int color) {
        return RenderTweaksConfig.enabled ? RenderTweaksConfig.fishingLineColor.getArgb() : color;
    }

    @ModifyArg(method = "stringVertex", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setLineWidth(F)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static float changeFishingLineWidth(float lineWidth) {
        return RenderTweaksConfig.enabled ? lineWidth * RenderTweaksConfig.fishingLineWidthMultiplier : lineWidth;
    }

    @ModifyArg(method = "vertex", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(I)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static int changeFishingBobberColor(int color) {
        return RenderTweaksConfig.enabled ? RenderTweaksConfig.fishingBobberColor.getArgb() : color;
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/projectile/FishingHook;Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;F)V", at = @At("TAIL"))
    private void markHookedOnCamera(FishingHook entity, FishingHookRenderState state, float partialTicks, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        Entity camera = client.getCameraEntity();
        boolean hookedOnCamera = RenderTweaksConfig.enabled
                && RenderTweaksConfig.hideBobberHookedOnSelf
                && camera != null
                && entity.getHookedIn() == camera
                && client.options.getCameraType().isFirstPerson();
        ((FishingHookRenderStateHook) state).rendertweaks$setHookedOnCamera(hookedOnCamera);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/FishingHookRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    private void hideHookedOnCamera(FishingHookRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
        if (((FishingHookRenderStateHook) state).rendertweaks$isHookedOnCamera()) ci.cancel();
    }
}
