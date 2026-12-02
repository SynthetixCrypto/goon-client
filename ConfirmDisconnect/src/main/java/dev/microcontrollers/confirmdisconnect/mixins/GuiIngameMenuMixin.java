package dev.microcontrollers.confirmdisconnect.mixins;

import dev.microcontrollers.confirmdisconnect.ConfirmDisconnectConfig;
import dev.microcontrollers.confirmdisconnect.ConfirmDisconnectGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.menu.GameMenuScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public class GuiIngameMenuMixin {

    @Inject(method = "buttonClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isIntegratedServerRunning()Z"), cancellable = true)
    public void actionPreformed(ButtonWidget button, CallbackInfo ci) {
        if (ConfirmDisconnectConfig.INSTANCE.mainToggle) {
            Minecraft.getInstance().openScreen(new ConfirmDisconnectGui(Minecraft.getInstance().screen));
            ci.cancel();
        }
    }

}
