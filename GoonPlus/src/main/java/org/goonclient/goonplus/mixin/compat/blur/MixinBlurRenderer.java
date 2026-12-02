package org.goonclient.goonplus.mixin.compat.blur;

import org.goonclient.compose.minecraft.screen.ComposeScreen;
import org.goonclient.goonplus.client.lobby.LobbyScene;
import org.goonclient.goonplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "eu.midnightdust.blur.BlurRenderer", remap = false)
public class MixinBlurRenderer {
    @Inject(method = "shouldBlur", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private static void goonplus$keepOwnScreensSharp(CallbackInfoReturnable<Boolean> cir) {
        if (LobbyScene.showing() || ClientPlatform.INSTANCE.currentScreen() instanceof ComposeScreen) cir.setReturnValue(false);
    }
}
