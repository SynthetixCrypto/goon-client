package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import org.goonclient.goonconfig.api.toggle.v1.ModToggle;
import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.redlimerl.detailab.events.DurabilityNotificationHandler", remap = false)
public class Mixin_Toggle_DetailArmorBarDurability {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("detailabreconst");

    @Inject(method = {"checkArmorDurability"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$skip1(CallbackInfo ci) {
        if (!goonconfig$toggle.isEnabled()) ci.cancel();
    }
}
