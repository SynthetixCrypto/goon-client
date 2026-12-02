package org.goonclient.goonplus.mixin.compat.goontime;

//? if < 26.1 && > 1.8.9 {
/*import net.minecraft.client.multiplayer.ClientLevel;
import org.goonclient.goonplus.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.ClientLevelData.class)
public class MixinGoonTimeLevelData {
    @Shadow private long dayTime;

    @Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
    private void goonplus$lobbyClock(CallbackInfoReturnable<Long> cir) {
        if (LobbyScene.terrainActive()) cir.setReturnValue(this.dayTime);
    }
}
*///?}
