package dev.goonclient.menu.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.IntSupplier;

/**
 * Goon background for the resource-loading screen. Vanilla still draws its own fade, logo
 * and progress bar; only the colour behind them changes.
 */
@Mixin(LoadingOverlay.class)
public class MixinLoadingOverlay {
    /** Goon near-black, RGB only: vanilla adds the fade alpha itself. */
    private static final int GOON_BACKGROUND = 0x07080A;

    //? if >= 26.1 {
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Ljava/util/function/IntSupplier;getAsInt()I"))
    //?} else {
    /*@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Ljava/util/function/IntSupplier;getAsInt()I"))
    *///?}
    private int goonmenu$background(IntSupplier supplier, Operation<Integer> original) {
        return GOON_BACKGROUND;
    }
}
//?} else {
/*import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

// 1.8.9 draws its splash screen directly in Minecraft; not branded yet.
@Mixin(Minecraft.class)
public class MixinLoadingOverlay {
}
*///?}
