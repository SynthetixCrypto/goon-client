package org.goonclient.betterscreens.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.Window;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import org.goonclient.betterscreens.BetterScreens;
import org.goonclient.betterscreens.ResolutionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("ConstantConditions")
@Mixin(Screen.class)
public class GuiScreenMixin_Scale {

    @ModifyVariable(method = "init", at = @At("HEAD"), ordinal = 0)
    private int betterscreens$modifyScreenWidth(int width) {
        if (Minecraft.getInstance().player != null && ((Object) this) instanceof InventoryMenuScreen) {
            int desiredScale = BetterScreens.config.getInventoryScale();
            ResolutionHelper.setCurrentScaleOverride(desiredScale);
            ResolutionHelper.setScaleOverride(desiredScale);
            Window resolution = new Window(Minecraft.getInstance());
            ResolutionHelper.setScaleOverride(-1);
            return resolution.getWidth();
        }

        return width;
    }

    @ModifyVariable(method = "init", at = @At("HEAD"), ordinal = 1)
    private int betterscreens$modifyScreenHeight(int height) {
        if (Minecraft.getInstance().player != null && ((Object) this) instanceof InventoryMenuScreen) {
            int desiredScale = BetterScreens.config.getInventoryScale();
            ResolutionHelper.setCurrentScaleOverride(desiredScale);
            ResolutionHelper.setScaleOverride(desiredScale);
            Window resolution = new Window(Minecraft.getInstance());
            ResolutionHelper.setScaleOverride(-1);
            return resolution.getHeight();
        }

        return height;
    }

    @Inject(method = "handleInputs", at = @At("HEAD"))
    private void betterscreens$handleModifiedInputHead(CallbackInfo ci) {
        if (Minecraft.getInstance().player != null && ((Object) this) instanceof InventoryMenuScreen) {
            ResolutionHelper.setScaleOverride(ResolutionHelper.getCurrentScaleOverride());
        }
    }

    @Inject(method = "handleInputs", at = @At("TAIL"))
    private void betterscreens$handleModifiedInputTail(CallbackInfo ci) {
        ResolutionHelper.setScaleOverride(-1);
    }
}
