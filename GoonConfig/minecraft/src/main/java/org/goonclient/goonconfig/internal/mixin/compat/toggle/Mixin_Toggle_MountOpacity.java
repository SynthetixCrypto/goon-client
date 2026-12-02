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
@Mixin(targets = "dev.microcontrollers.mountopacity.hook.EntityHook", remap = false)
public class Mixin_Toggle_MountOpacity {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("mountopacity");

    @Inject(method = "setOpacity(I)I", at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$keepColor(int color, CallbackInfoReturnable<Integer> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(color);
    }
}
