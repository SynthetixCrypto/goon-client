package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import com.llamalad7.mixinextras.sugar.Local;
import org.goonclient.goonconfig.api.toggle.v1.ModToggle;
import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.goonclient.goonconfig.internal.compat.toggle.ModGates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.isxander.zoomify.Zoomify", remap = false)
public class Mixin_Toggle_Zoomify {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("zoomify");

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 0)
    private void goonconfig$stopZooming(CallbackInfo ci) {
        if (goonconfig$toggle.isEnabled()) return;
        ModGates.resetZoomify();
        ci.cancel();
    }

    @Inject(method = "getZoomDivisor", at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$noZoom(CallbackInfoReturnable<Float> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(1.0F);
    }

    @Inject(method = "shouldRenderOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$vanillaSpyglass(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) boolean scoping) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(scoping);
    }
}
