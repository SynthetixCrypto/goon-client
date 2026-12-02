package org.goonclient.goonplus.mixin.compat.goonconfig;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import org.goonclient.goonplus.client.lobby.StartupSounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

//? if > 1.8.9
import java.util.concurrent.CompletableFuture;

@Pseudo
@Mixin(targets = "org.goonclient.goonconfig.internal.ui.sound.ExternalSounds", remap = false)
public class MixinExternalSounds {
    //? if > 1.8.9 {
    @WrapOperation(
            method = "*",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;", remap = true),
            remap = false,
            require = 0,
            expect = 0
    )
    private static CompletableFuture<Void> goonplus$reloadOnlySounds(Minecraft minecraft, Operation<CompletableFuture<Void>> original) {
        return StartupSounds.reload(minecraft, original);
    }
    //?} else {
    /*@WrapOperation(
            method = "*",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;reloadResources()V", remap = true),
            remap = false,
            require = 0,
            expect = 0
    )
    private static void goonplus$reloadOnlySounds(Minecraft minecraft, Operation<Void> original) {
        StartupSounds.reload(minecraft, original);
    }
    *///?}
}
