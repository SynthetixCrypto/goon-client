package dev.microcontrollers.overlaytweaks.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.microcontrollers.overlaytweaks.config.OverlayTweaksConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.ElderGuardianParticle;
import net.minecraft.client.particle.ElderGuardianParticleGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ElderGuardianParticleGroup.ElderGuardianParticleRenderState.class)
public class ElderGuardianParticleRenderState {
    @ModifyArg(method = "fromParticle", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I"), index = 0)
    private static float changeElderGuardianOpacity(float g) {
        return OverlayTweaksConfig.enabled ? g * OverlayTweaksConfig.elderGuardianOpacity / 100F / 0.55F : g;
    }

    // just cancel everything if it's 0 anyway
    @Inject(method = "fromParticle", at = @At("HEAD"), cancellable = true)
    private static void removeElderGuardianJumpscare(CallbackInfoReturnable<ElderGuardianParticleGroup.ElderGuardianParticleRenderState> cir) {
        if (OverlayTweaksConfig.enabled && OverlayTweaksConfig.elderGuardianOpacity == 0F) cir.cancel();
    }

    @Inject(method = "fromParticle", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", shift = At.Shift.AFTER))
    private static void changeElderGuardianScale(ElderGuardianParticle particle, Camera camera, float partialTickTime, CallbackInfoReturnable<ElderGuardianParticleGroup.ElderGuardianParticleRenderState> cir, @Local(name = "poseStack") PoseStack poseStack) {
        if (OverlayTweaksConfig.enabled) {
            poseStack.scale(OverlayTweaksConfig.elderGuardianScale, OverlayTweaksConfig.elderGuardianScale, OverlayTweaksConfig.elderGuardianScale);
        }
    }
}
