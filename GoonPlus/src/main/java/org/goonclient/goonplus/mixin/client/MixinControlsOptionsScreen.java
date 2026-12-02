package org.goonclient.goonplus.mixin.client;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.options.ControlsOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import org.goonclient.goonplus.client.features.PylonRawInput;
import org.goonclient.goonplus.client.features.SensitivityConverter;
import org.goonclient.goonplus.client.gui.SensitivityConverterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ControlsOptionsScreen.class)
public abstract class MixinControlsOptionsScreen extends Screen {
    @Unique
    private static final int goonplus$CONVERT_BUTTON = 8675310;

    @Shadow
    private GameOptions options;

    @Inject(method = "init", at = @At("RETURN"))
    private void goonplus$addConvertButton(CallbackInfo ci) {
        if (PylonRawInput.isAvailable()) {
            this.buttons.add(new ButtonWidget(goonplus$CONVERT_BUTTON, this.width / 2 + 5, 18 + 24, 150, 20, goonplus$rawInputLabel()));
            return;
        }
        if (!SensitivityConverter.INSTANCE.isWindows()) return;
        this.buttons.add(new ButtonWidget(goonplus$CONVERT_BUTTON, this.width / 2 + 5, 18 + 24, 150, 20, "Convert Sensitivity..."));
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void goonplus$openConverter(ButtonWidget button, CallbackInfo ci) {
        if (button.id != goonplus$CONVERT_BUTTON) return;
        ci.cancel();

        if (PylonRawInput.isAvailable()) {
            PylonRawInput.setEnabled(!PylonRawInput.getEnabled());
            button.message = goonplus$rawInputLabel();
            return;
        }
        this.minecraft.openScreen(new SensitivityConverterScreen(this, this.options));
    }

    @Unique
    private static String goonplus$rawInputLabel() {
        return "Raw Input: " + (PylonRawInput.getEnabled() ? "ON" : "OFF");
    }
}
*///?}
