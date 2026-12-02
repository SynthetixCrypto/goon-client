package org.goonclient.goonplus.mixin.compat.renderscale;

//? if >= 1.21.4 {
import org.goonclient.goonplus.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.zelo.renderscale.RenderScale", remap = false)
public abstract class MixinRenderScaleLobby {
    @Unique private boolean goonplus$lobbyNative;
    @Unique private boolean goonplus$targetReady;
    @Unique private boolean goonplus$skippedScale;

    @Shadow public abstract void resizeRenderTarget();

    @Inject(method = "getRenderScaleFactor", at = @At("HEAD"), cancellable = true, require = 0)
    private void goonplus$nativeLobby(CallbackInfoReturnable<Double> cir) {
        if (LobbyScene.showing()) cir.setReturnValue(1.0);
    }

    @Inject(method = "setShouldScale", at = @At("HEAD"), cancellable = true, require = 0)
    private void goonplus$keepLobbyTarget(boolean shouldScale, CallbackInfo ci) {
        if (shouldScale) {
            goonplus$skippedScale = goonplus$targetReady && LobbyScene.showing();
            goonplus$targetReady = true;
            if (goonplus$skippedScale) ci.cancel();
        } else if (goonplus$skippedScale) {
            goonplus$skippedScale = false;
            ci.cancel();
        }
    }

    @Inject(method = "updateDynamicScale", at = @At("RETURN"), require = 0)
    private void goonplus$resizeForLobby(CallbackInfo ci) {
        boolean lobby = LobbyScene.showing();
        if (lobby == goonplus$lobbyNative) return;
        goonplus$lobbyNative = lobby;
        resizeRenderTarget();
    }
}
//?}
