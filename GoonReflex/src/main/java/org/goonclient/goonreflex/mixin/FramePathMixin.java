package org.goonclient.goonreflex.mixin;

import org.goonclient.goonreflex.LowLatency;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "org.polyfrost.polydium.client.perf.FramePath")
public class FramePathMixin {
    @ModifyVariable(method = "beginFrame", at = @At("HEAD"), argsOnly = true)
    private static boolean goonreflex$deferAcquire(final boolean eligible) {
        return eligible && LowLatency.allowsDeferredAcquire();
    }
}
