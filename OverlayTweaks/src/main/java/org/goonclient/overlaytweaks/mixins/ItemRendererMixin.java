package org.goonclient.overlaytweaks.mixins;


import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.util.math.MathHelper;
import org.goonclient.overlaytweaks.OverlayTweaks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemRendererMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Unique
    private float overlaytweaks$partialTicksCopy;

    @Inject(method = "renderInWaterEffect", at = @At("HEAD"), cancellable = true)
    private void overlaytweaks$removeWaterOverlay(CallbackInfo ci) {
        if (OverlayTweaks.config.removeWaterOverlay) {
            ci.cancel();
        }
    }

    @Inject(method = "renderScreenEffects", at = @At("HEAD"))
    private void overlaytweaks$copyPartialTicksValue(float partialTicks, CallbackInfo ci) {
        this.overlaytweaks$partialTicksCopy = partialTicks;
    }

    @Inject(method = "renderOnFireEffect", at = @At("HEAD"), cancellable = true)
    private void overlaytweaks$changeHeightAndFixOverlay(CallbackInfo ci) {
        if (this.minecraft.getBlocksAtlas().getSprite("minecraft:blocks/fire_layer_1").getFrameCount() == 0) {
            ci.cancel();
            return;
        }

        GlStateManager.pushMatrix();
        GlStateManager.translatef(0f, OverlayTweaks.config.fireOverlayHeight, 0f);
    }

    @Inject(method = "renderOnFireEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;pushMatrix()V", shift = At.Shift.AFTER))
    private void overlaytweaks$enableFireOpacity(CallbackInfo ci) {
        float fireOpacity = overlaytweaks$getFireOpacity();
        if (fireOpacity == 1.0f) return;
        GlStateManager.color4f(1, 1, 1, fireOpacity);
    }

    @Inject(method = "renderOnFireEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;popMatrix()V"))
    private void overlaytweaks$disableFireOpacity(CallbackInfo ci) {
        GlStateManager.color4f(1, 1, 1, 1);
    }

    @Inject(
        method = "renderOnFireEffect",
        at = @At("TAIL")
    )
    private void overlaytweaks$popMatrix(CallbackInfo ci) {
        GlStateManager.popMatrix();
    }

    @Inject(method = "renderScreenEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/ItemInHandRenderer;renderInWallEffect(FLnet/minecraft/client/render/texture/TextureAtlasSprite;)V"))
    private void overlaytweaks$beforeBlockInHandRender(float partialTicks, CallbackInfo ci) {
        float brightness = OverlayTweaks.config.suffocationOverlayBrightness / 100f;
        if (brightness < 1.0f) {
            GlStateManager.color4f(brightness, brightness, brightness, 1.0f);
        }
    }


    @Unique
    private float overlaytweaks$getFireOpacity() {
        float fireOpacity = OverlayTweaks.config.fireOverlayOpacity / 100f;
        StatusEffect fireResistancePotion = StatusEffect.FIRE_RESISTANCE;
        if (OverlayTweaks.config.hideFireOverlayWithFireResistance && this.minecraft.player.hasStatusEffect(fireResistancePotion)) {
            int duration = this.minecraft.player.getEffectInstance(fireResistancePotion).getDuration();
            fireOpacity *= duration > 100 ? 0.0F : 0.5F - MathHelper.sin(((float) duration - this.overlaytweaks$partialTicksCopy) * (float) Math.PI * 0.2F) * 0.5F;
        }
        return fireOpacity;
    }
}
