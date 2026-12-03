package dev.microcontrollers.overlaytweaks.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import dev.microcontrollers.overlaytweaks.config.OverlayTweaksConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Hud.class)
public class HudMixin {
    @Definition(id = "extractTextureOverlay", method = "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V")
    @Expression("this.extractTextureOverlay(?, ?, @(1.0))")
    @ModifyExpressionValue(method = "extractCameraOverlays", at = @At("MIXINEXTRAS:EXPRESSION"))
    private float changeEquippableOpacity(float opacity) {
        return OverlayTweaksConfig.enabled ? OverlayTweaksConfig.equipableOpacity / 100F : opacity;
    }

    @Definition(id = "extractTextureOverlay", method = "Lnet/minecraft/client/gui/Hud;extractTextureOverlay(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;F)V")
    @Definition(id = "player", local = @Local(type = LocalPlayer.class, name = "player"))
    @Definition(id = "getPercentFrozen", method = "Lnet/minecraft/client/player/LocalPlayer;getPercentFrozen()F")
    @Expression("this.extractTextureOverlay(?, ?, @(player.getPercentFrozen()))")
    @ModifyExpressionValue(method = "extractCameraOverlays", at = @At("MIXINEXTRAS:EXPRESSION"))
    private float changeFreezingOpacity(float opacity) {
        if (!OverlayTweaksConfig.enabled) return opacity;
        return opacity * OverlayTweaksConfig.freezingOpacity / 100F;
    }

    @WrapOperation(method = "extractSpyglassOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private void changeSpyglassOpacity(GuiGraphicsExtractor instance, RenderPipeline renderPipeline, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight, Operation<Void> original) {
        if (!OverlayTweaksConfig.enabled || OverlayTweaksConfig.spyglassOpacity == 100F) original.call(instance, renderPipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        else instance.blit(renderPipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight, ARGB.colorFromFloat(OverlayTweaksConfig.spyglassOpacity / 100F,1F, 1F, 1F));
    }

    @Definition(id = "fill", method = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;IIIII)V")
    @Expression("?.fill(?, ?, ?, ?, ?, @(-16777216))")
    @ModifyExpressionValue(method = "extractSpyglassOverlay", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int changeSpyglassColor(int original) {
        return OverlayTweaksConfig.enabled ? OverlayTweaksConfig.spyglassColor.getArgb() : original;
    }

    @WrapOperation(method = "extractPortalOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;white(F)I"))
    private int changeNetherPortalOpacity(float alpha, Operation<Integer> original) {
        if (!OverlayTweaksConfig.enabled) return original.call(alpha);
        return original.call(alpha * (OverlayTweaksConfig.netherPortalOpacity / 100F));
    }
}
