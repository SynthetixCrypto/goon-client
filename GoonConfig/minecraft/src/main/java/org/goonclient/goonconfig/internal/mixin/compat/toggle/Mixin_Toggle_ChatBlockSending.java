package org.goonclient.goonconfig.internal.mixin.compat.toggle;

import org.goonclient.goonconfig.api.ui.v1.ModToggles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "tomeko.chatblock.chat.BlockSendingWords", remap = false)
public class Mixin_Toggle_ChatBlockSending {

    @Inject(method = {"register$allowSending", "register$allowSending$0"}, at = @At("HEAD"), cancellable = true, require = 0)
    private static void goonconfig$force1(CallbackInfoReturnable<Boolean> cir) {
        if (!ModToggles.isEnabled("chatblock")) cir.setReturnValue(true);
    }
}
