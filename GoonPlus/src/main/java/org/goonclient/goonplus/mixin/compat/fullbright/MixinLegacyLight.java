package org.goonclient.goonplus.mixin.compat.fullbright;

import net.minecraft.client.Minecraft;
import org.goonclient.goonplus.api.lobby.LobbyApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "org.goonclient.fullbright.legacy.LegacyLight", remap = false)
public class MixinLegacyLight {
    @Inject(method = {"shouldBrighten", "shouldBrightenOnClient"}, at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private static void goonplus$keepLobbyLighting(CallbackInfoReturnable<Boolean> cir) {
        if (goonplus$outsideWorld()) cir.setReturnValue(false);
    }

    @Unique
    private static boolean goonplus$outsideWorld() {
        //? if > 1.8.9 {
        return LobbyApi.isRendering() || LobbyApi.isBuilding() || Minecraft.getInstance().level == null;
        //?} else {
        /*return LobbyApi.isRendering() || LobbyApi.isBuilding() || Minecraft.getInstance().world == null;
        *///?}
    }
}
