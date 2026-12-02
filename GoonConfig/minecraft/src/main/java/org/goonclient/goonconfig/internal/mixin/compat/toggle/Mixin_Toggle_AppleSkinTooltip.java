package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "squeek.appleskin.client.TooltipOverlayHandler", remap = false)
public class Mixin_Toggle_AppleSkinTooltip {

    @Inject(method = {"onItemTooltip"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void goonconfig$skip1(CallbackInfo ci) {
        if (!ModToggles.isEnabled("appleskin")) ci.cancel();
    }
}
