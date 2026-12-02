package org.goonclient.betterscreens.mixins.containeropacity;

import net.minecraft.client.gui.screen.game.inventory.ChestScreen;
import org.goonclient.betterscreens.ContainerOpacityHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChestScreen.class)
public class GuiChestMixin {
    @Inject(method = "renderMenuBackground", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screen/game/inventory/ChestScreen;drawTexture(IIIIII)V", ordinal = 0))
    private void patcher$beginContainerOpacity(CallbackInfo ci) {
        ContainerOpacityHook.beginTransparency();
    }

    @Inject(method = "renderMenuBackground", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screen/game/inventory/ChestScreen;drawTexture(IIIIII)V", ordinal = 1, shift = At.Shift.AFTER))
    private void patcher$endContainerOpacity(CallbackInfo ci) {
        ContainerOpacityHook.endTransparency();
    }
}
