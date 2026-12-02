package org.goonclient.goonconfig.internal.mixin.compat.moulconfig;

//? if moul_compat {
import io.github.notenoughupdates.moulconfig.Config;
import io.github.notenoughupdates.moulconfig.processor.MoulConfigProcessor;
import org.goonclient.goonconfig.internal.utils.MoulConfigProcessorAccessor;
import org.goonclient.goonconfig.relocator.annotations.MoulConfig;
import org.goonclient.goonconfig.relocator.annotations.RelocatedMixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@MoulConfig
@RelocatedMixin
@Mixin(value = MoulConfigProcessor.class, remap = false)
public class Mixin_MoulConfigProcessor<T extends Config> implements MoulConfigProcessorAccessor<T> {

    @Final
    @Shadow
    private T configBaseObject;

    public T goonconfig$getConfig() {
        return this.configBaseObject;
    }

}
//? }
