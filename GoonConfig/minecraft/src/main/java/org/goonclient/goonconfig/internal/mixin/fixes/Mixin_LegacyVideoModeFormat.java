package org.goonclient.goonconfig.internal.mixin.fixes;

//? if >= 26.3 {
import com.mojang.blaze3d.platform.VideoMode;
import org.goonclient.goonconfig.internal.utils.LegacyVideoModeFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(VideoMode.class)
public class Mixin_LegacyVideoModeFormat {
    @ModifyVariable(method = "read", at = @At("HEAD"), argsOnly = true)
    private static String goonconfig$readLegacyFormat(String mode) {
        return LegacyVideoModeFormat.toJson(mode);
    }
}
//?}
