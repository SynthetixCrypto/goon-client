package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import org.goonclient.goonconfig.api.toggle.v1.ModToggle;
import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.provismet.tooltipscroll.ScrollTracker", remap = false)
public class Mixin_Toggle_TooltipScroll {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("tooltipscroll");

    @Inject(method = {"update", "alignToTop"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$skip1(CallbackInfo ci) {
        if (!goonconfig$toggle.isEnabled()) ci.cancel();
    }

    @Inject(method = {"getXOffset", "getYOffset"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$noOffset(CallbackInfoReturnable<Integer> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(0);
    }

    @Inject(method = "hasMoved", at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$leaveTooltipInPlace(CallbackInfoReturnable<Boolean> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(true);
    }
}
