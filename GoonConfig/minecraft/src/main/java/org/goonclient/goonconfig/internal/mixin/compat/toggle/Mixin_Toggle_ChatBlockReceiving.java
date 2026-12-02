package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "tomeko.chatblock.chat.BlockReceivingMessages", remap = false)
public class Mixin_Toggle_ChatBlockReceiving {

    @Inject(method = {"allowReceiving"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void goonconfig$force1(CallbackInfoReturnable<Boolean> cir) {
        if (!ModToggles.isEnabled("chatblock")) cir.setReturnValue(true);
    }
}
