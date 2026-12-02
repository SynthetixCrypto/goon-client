package org.goonclient.goonplus.mixin.compat.goontime;

//? if >= 26.1 && < 26.3 {
/*import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.ClientClockManager$ClockInstance")
public interface GoonTimeClockInstanceAccessor {
    @Accessor("totalTicks")
    long goonplus$totalTicks();
}
*///?}
