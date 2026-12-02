package org.goonclient.betterscreens.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.platform.GlStateManager;
import org.goonclient.betterscreens.BetterScreens;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;


@Mixin(Screen.class)
public class GuiScreenMixin_BackgroundOpacity {

    @Shadow
    public Minecraft minecraft;
    @Shadow
    public int width;
    @Shadow
    public int height;

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void betterscreens$cancelRendering(CallbackInfo ci) {
        if (BetterScreens.config.containerBackgroundOpacity == 0 && this.minecraft.world != null) {
            // Some guis (for example, the advancements gui) depend on the depth buffer having the rectangle from
            // the background in it. So, we draw a similar rectangle to only the depth buffer.
            GlStateManager.colorMask(false, false, false, false);
            GuiElement.fill(0, 0, this.width, this.height, -1);
            GlStateManager.colorMask(true, true, true, true);

            ci.cancel();
        }
    }

    @ModifyArgs(method = "renderBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/Screen;fillGradient(IIIIII)V"))
    private void betterscreens$modifyColor(Args args) {
        if (BetterScreens.config.containerBackgroundOpacity != 0) {
            args.set(4, betterscreens$getOpacity(args.get(4), Math.max(BetterScreens.config.containerBackgroundOpacity / 100F - 16 / 255F, 0)));
            args.set(5, betterscreens$getOpacity(args.get(4), Math.max(BetterScreens.config.containerBackgroundOpacity / 100F, 0)));
        }
    }

    @Unique
    private int betterscreens$getOpacity(int color, float opacity) {
        return (int) (opacity * 255) << 24 | (color & 0xFFFFFF);
    }
}
