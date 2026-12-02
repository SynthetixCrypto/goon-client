package org.goonclient.goonplus.mixin.compat.evergreenhud;

import org.goonclient.goonplus.client.gui.MainMenuReplacement;
import org.goonclient.goonplus.client.lobby.LobbyScene;
import org.goonclient.goonplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.goonclient.evergreenhud.client.hud.media.MediaHud", remap = false)
public class MixinEvergreenMediaHud {
    @Inject(method = "click", at = @At("HEAD"), cancellable = true, require = 0)
    private void goonplus$ignoreClicksBehindMenu(CallbackInfo ci) {
        if (LobbyScene.showing() || MainMenuReplacement.isMenu(ClientPlatform.INSTANCE.currentScreen())) ci.cancel();
    }
}
