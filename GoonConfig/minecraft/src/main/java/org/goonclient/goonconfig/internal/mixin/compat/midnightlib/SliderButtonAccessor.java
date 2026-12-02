package org.goonclient.goonconfig.internal.mixin.compat.midnightlib;

//? if midnightlib_compat {
import net.minecraft.client.gui.components.AbstractSliderButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractSliderButton.class)
public interface SliderButtonAccessor {
    @Accessor("value")
    double goonconfig$getValue();

    @Invoker("setValue")
    void goonconfig$setValue(double value);
}
//? }
