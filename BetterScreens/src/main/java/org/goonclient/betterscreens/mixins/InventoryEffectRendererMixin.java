package org.goonclient.betterscreens.mixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.client.gui.screen.game.inventory.PlayerInventoryScreen;
import net.minecraft.inventory.menu.InventoryMenu;
import org.goonclient.betterscreens.BetterScreens;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerInventoryScreen.class)
public abstract class InventoryEffectRendererMixin extends InventoryMenuScreen {

    public InventoryEffectRendererMixin(InventoryMenu inventorySlotsIn) {
        super(inventorySlotsIn);
    }

    @WrapWithCondition(
        method = "checkStatusEffects",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/gui/screen/game/inventory/PlayerInventoryScreen;x:I"
        )
    )
    private boolean betterscreens$modifyPotionEffectLogic(PlayerInventoryScreen instance, int value) {
        if (BetterScreens.config.inventoryPosition) {
            this.x = (this.width - this.backgroundWidth) / 2;
            return false;
        }
        return true;
    }
}
