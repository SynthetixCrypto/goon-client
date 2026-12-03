package dev.microcontrollers.overlaytweaks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.microcontrollers.overlaytweaks.config.OverlayTweaksConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
//~ if <= 26.2 'UvMapping' -> 'TextureAtlasSprite'
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    //~ if <= 26.2 'UvMapping' -> 'TextureAtlasSprite' {
    @WrapOperation(method = "renderHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/UvMapping;)V"))
    private void renderTransparentArm(SubmitNodeCollector instance, ModelPart modelPart, PoseStack poseStack, RenderType renderType, int lightCoords, int overlayTexture, UvMapping uvMapping, Operation<Void> original) {
        AbstractClientPlayer player = Minecraft.getInstance().player;
        if (OverlayTweaksConfig.enabled && player != null && player.isInvisible()) instance.submitModelPart(modelPart, poseStack, renderType, lightCoords, overlayTexture, uvMapping, ARGB.colorFromFloat(OverlayTweaksConfig.handInvisibilityOpacity / 100F, 1F, 1F, 1F), /*? if >= 26.3 {*/ 0 /*?} else {*/ /*null *//*?}*/);
        else original.call(instance, modelPart, poseStack, renderType, lightCoords, overlayTexture, uvMapping);
    }
    //~}
}
