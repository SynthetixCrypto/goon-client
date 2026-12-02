package org.goonclient.goonconfig.internal.mixin.compat.skyblocker;

//? if skyblocker_compat {
/*import de.hysky.skyblocker.skyblock.tabhud.screenbuilder.LayerBuilder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.goonclient.goonconfig.internal.compat.SkyblockerWidgetCompat;
import org.goonclient.goonconfig.internal.ui.hud.CompatOverlayRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(LayerBuilder.class)
public class Mixin_SkyblockerLayerBuilder {

    @Inject(method = "extractRenderStates", at = @At("HEAD"), cancellable = true, require = 0)
    private void goonconfig$suppressWhileEditing(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, boolean config, CallbackInfo ci) {
        if (CompatOverlayRenderer.goonConfigScreenOpen() && !SkyblockerWidgetCompat.isRedrawing()) {
            ci.cancel();
        }
    }
}
*///? }
