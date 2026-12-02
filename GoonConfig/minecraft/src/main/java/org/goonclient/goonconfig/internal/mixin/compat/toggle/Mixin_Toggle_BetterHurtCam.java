package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import org.goonclient.goonconfig.api.toggle.v1.ModToggle;
import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.goonclient.goonconfig.internal.compat.toggle.ModGates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.uku3lig.betterhurtcam.BetterHurtCam", remap = false)
public class Mixin_Toggle_BetterHurtCam {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("betterhurtcam");

    @Inject(method = {"isEnabled", "isHeartBlinkEnabled"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$force1(CallbackInfoReturnable<Boolean> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(true);
    }

    @Inject(method = "getMultiplier", at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$fullTilt(CallbackInfoReturnable<Double> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(1.0);
    }

    @Inject(method = "getType", at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$vanillaTilt(CallbackInfoReturnable<Object> cir) {
        if (goonconfig$toggle.isEnabled()) return;
        Object vanilla = ModGates.enumConstant("net.uku3lig.betterhurtcam.HurtCamType", "YAW_BASED");
        if (vanilla != null) cir.setReturnValue(vanilla);
    }
}
