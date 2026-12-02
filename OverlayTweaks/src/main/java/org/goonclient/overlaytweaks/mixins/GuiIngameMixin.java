package org.goonclient.overlaytweaks.mixins;

import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.Window;
import org.goonclient.overlaytweaks.OverlayTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(GameGui.class)
public class GuiIngameMixin {

    @Shadow
    public float vignetteBrightness;

    @Inject(method = "renderVignette", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;disableDepthTest()V"))
    private void overlaytweaks$beforeVignette(float lightLevel, Window scaledRes, CallbackInfo ci) {
        if (OverlayTweaks.config.customVignetteDarkness) {
            this.vignetteBrightness = (float) OverlayTweaks.config.customVignetteDarknessValue / 100;
        }
    }

    @ModifyArgs(method = "renderNauseaOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;color4f(FFFF)V"))
    private void overlaytweaks$modifyPortalColor(Args args) {
        float alpha = (float) OverlayTweaks.config.netherPortalOpacity / 100;
        args.set(3, (float) args.get(3) * alpha);
    }

    @Inject(method = "renderPumpkinOverlay", at = @At("HEAD"), cancellable = true)
    private void patcher$cancelPumpkinOverlay(Window scaledRes, CallbackInfo ci) {
        if (OverlayTweaks.config.pumpkinOverlayOpacity == 0) ci.cancel();
    }

    @ModifyArg(method = "renderPumpkinOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;color4f(FFFF)V"), index = 3)
    private float patcher$modifyPumpkinOpacity(float alpha) {
        return OverlayTweaks.config.pumpkinOverlayOpacity / 100f;
    }
}
