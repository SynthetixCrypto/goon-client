package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import org.goonclient.goonconfig.api.toggle.v1.ModToggle;
import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.codeberg.chromatic.fovchanger.option.FOVChangerConfig", remap = false)
public class Mixin_Toggle_FovChanger {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("fovchanger");

    @Inject(
        method = {"getSpeed", "getFreezing", "getSprint", "getAiming", "getFlying", "getSubmerged"},
        at = @At("HEAD"), cancellable = true, require = 0
    )
    private static void goonconfig$vanillaFov(CallbackInfoReturnable<Float> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(1.0F);
    }
}
