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
@Mixin(targets = "tomeko.hymod.location.HypixelPackets", remap = false)
public class Mixin_Toggle_HyModLocation {
    @Unique
    private static final ModToggle goonconfig$toggle = ModToggles.handle("hymod");

    @Inject(method = {"getOnHypixel", "getInLobby", "getInBedwars", "getInSkywars", "getInDuels", "getInMurderMystery", "getInArcade", "getInAssassins", "getInFarmHunt"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void goonconfig$force1(CallbackInfoReturnable<Boolean> cir) {
        if (!goonconfig$toggle.isEnabled()) cir.setReturnValue(false);
    }
}
