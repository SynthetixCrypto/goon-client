package dev.goonclient.menu.mixin;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.NativeImage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.IOException;
import java.io.InputStream;

/**
 * Swaps the Mojang Studios logo for the Goon logo on the loading screen.
 *
 * <p>Vanilla draws its logo as a 4:1 banner stored in a square image: the top half is the
 * banner's left half and the bottom half is its right half. {@code loading/logo.png} uses the
 * same layout, so vanilla's own drawing, scaling and fading work unchanged.
 */
@Mixin(targets = "net.minecraft.client.gui.screens.LoadingOverlay$LogoTexture")
public class MixinLogoTexture {
    private static final String LOGO = "/assets/goonmenu/loading/logo.png";

    //? if >= 1.21.4 {
    @WrapOperation(method = "loadContents", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;read(Ljava/io/InputStream;)Lcom/mojang/blaze3d/platform/NativeImage;"))
    //?} else {
    /*@WrapOperation(method = "getTextureImage", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;read(Ljava/io/InputStream;)Lcom/mojang/blaze3d/platform/NativeImage;"))
    *///?}
    private NativeImage goonmenu$logo(InputStream vanilla, Operation<NativeImage> original) throws IOException {
        InputStream goon = MixinLogoTexture.class.getResourceAsStream(LOGO);
        if (goon == null) {
            return original.call(vanilla);
        }
        try (goon) {
            return original.call(goon);
        }
    }
}
//?} else {
/*import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;

// 1.8.9 loads its splash logo directly in Minecraft; not branded yet.
@Mixin(Minecraft.class)
public class MixinLogoTexture {
}
*///?}
