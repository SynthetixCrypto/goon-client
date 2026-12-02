package org.goonclient.betterscreens.mixins;

import net.minecraft.client.render.Window;
import net.minecraft.client.options.GameOptions;
import org.objectweb.asm.Opcodes;
import org.goonclient.betterscreens.ResolutionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Window.class)
public class ScaledResolutionMixin {
    @Redirect(method = "<init>", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;guiScale:I", opcode = Opcodes.GETFIELD))
    private int patcher$modifyScale(GameOptions gameSettings) {
        int scale = ResolutionHelper.getScaleOverride();
        return scale >= 0 ? scale : gameSettings.guiScale;
    }
}
