package dev.goonclient.menu.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.GameRenderer;
import dev.goonclient.menu.gui.MainMenuReplacement;
import dev.goonclient.menu.gui.GoonMenuScreen;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//?} else {
/*import net.minecraft.client.render.GameRenderer;
*///?}
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {
    //? if > 1.8.9 {
    @Unique
    private static final int GOONMENU_PANORAMA_BLUR_RADIUS = 7;

    @ModifyExpressionValue(
        //? if >= 26.1 {
        method = "extractOptions",
        //?} elif >= 1.21.8 {
        /*method = "render",
        *///?} else {
        /*method = "processBlurEffect",
        *///?}
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getMenuBackgroundBlurriness()I")
    )
    private int goonmenu$forcePanoramaBlurRadius(int original) {
        return MainMenuReplacement.currentScreen() instanceof GoonMenuScreen ? GOONMENU_PANORAMA_BLUR_RADIUS : original;
    }
    //?}
}
