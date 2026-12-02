package org.goonclient.goonplus.mixin.client.lobby;

//? if = 1.8.9 {
/*import net.minecraft.client.world.ClientWorld;
import org.goonclient.goonplus.client.lobby.LobbyCapture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientWorld.class)
public class MixinClientWorld {
    @Inject(method = "disconnect()V", at = @At("HEAD"))
    private void goonplus$captureBeforeDisconnect(CallbackInfo ci) {
        LobbyCapture.onLeave();
    }
}
*///?}
