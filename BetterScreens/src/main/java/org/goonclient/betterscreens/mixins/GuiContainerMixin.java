package org.goonclient.betterscreens.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.client.options.GameOptions;
import org.goonclient.betterscreens.BetterScreens;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InventoryMenuScreen.class)
public class GuiContainerMixin {
    @WrapOperation(method = "mouseClicked", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;touchscreen:Z", ordinal = 0))
    private boolean betterscreens$checkSetting(GameOptions instance, Operation<Boolean> original) {
        return BetterScreens.config.clickOutOfContainers || instance.touchscreen;
    }
}
