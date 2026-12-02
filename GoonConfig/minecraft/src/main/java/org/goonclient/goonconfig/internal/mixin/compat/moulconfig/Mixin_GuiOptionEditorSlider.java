package org.goonclient.goonconfig.internal.mixin.compat.moulconfig;

//? if moul_compat {
import io.github.notenoughupdates.moulconfig.gui.editors.GuiOptionEditorSlider;
import io.github.notenoughupdates.moulconfig.processor.ProcessedOption;
import org.goonclient.goonconfig.internal.compat.GuiOptionEditorSliderAccessor;
import org.goonclient.goonconfig.relocator.annotations.MoulConfig;
import org.goonclient.goonconfig.relocator.annotations.RelocatedMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@MoulConfig
@RelocatedMixin
@Mixin(value = GuiOptionEditorSlider.class, remap = false)
public class Mixin_GuiOptionEditorSlider implements GuiOptionEditorSliderAccessor {

    @Unique
    private float goonconfig$minValue;
    @Unique
    private float goonconfig$maxValue;
    @Unique
    private float goonconfig$minStep;

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    public void meow(ProcessedOption option, float minValue, float maxValue, float minStep, CallbackInfo ci) {
        this.goonconfig$minValue = minValue;
        this.goonconfig$maxValue = maxValue;
        this.goonconfig$minStep = minStep;
    }

    @Override
    public float getGoonconfig$minValue() {
        return goonconfig$minValue;
    }

    @Override
    public float getGoonconfig$maxValue() {
        return goonconfig$maxValue;
    }

    @Override
    public float getGoonconfig$minStep() {
        return goonconfig$minStep;
    }
}
//? }