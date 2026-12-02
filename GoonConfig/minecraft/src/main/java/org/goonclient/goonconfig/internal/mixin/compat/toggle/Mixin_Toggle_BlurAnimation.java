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
@Mixin(targets = "eu.midnightdust.blur.animations.AbstractAnimationHandler", remap = false)
public class Mixin_Toggle_BlurAnimation {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("blur");

    @Inject(method = "getCurrentValue", at = @At("HEAD"), cancellable = true, require = 0)
    private void goonconfig$fullRadius(CallbackInfoReturnable<Float> cir) {
        if (goonconfig$toggle.isEnabled()) return;
        if (((Object) this).getClass().getName().endsWith("BlurRadiusAnimationHandler")) cir.setReturnValue(1.0F);
    }
}
