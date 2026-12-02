package org.goonclient.goonconfig.internal.mixin.compat.moulconfig;

//? if moul_compat {
import io.github.notenoughupdates.moulconfig.processor.ConfigProcessorDriver;
import io.github.notenoughupdates.moulconfig.processor.ConfigStructureReader;
import io.github.notenoughupdates.moulconfig.processor.MoulConfigProcessor;
import org.goonclient.goonconfig.internal.compat.MoulConfigCompat;
import org.goonclient.goonconfig.internal.utils.MoulConfigProcessorAccessor;
import org.goonclient.goonconfig.relocator.annotations.MoulConfig;
import org.goonclient.goonconfig.relocator.annotations.RelocatedMixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@MoulConfig
@RelocatedMixin
@Mixin(value = ConfigProcessorDriver.class, remap = false)
public class Mixin_ConfigProcessorDriver {

    @Shadow
    @Final
    public ConfigStructureReader reader;

    @Inject(at = @At("TAIL"), method = "processConfig", require = 0)
    public void processorEndConfig(CallbackInfo ci) {
        if (reader instanceof MoulConfigProcessor<?> && reader instanceof MoulConfigProcessorAccessor) {
            MoulConfigCompat.parseMoulconfig(
                    (MoulConfigProcessor<?>) reader,
                    ((MoulConfigProcessorAccessor<?>) reader).goonconfig$getConfig());
        }
    }
}
//? }