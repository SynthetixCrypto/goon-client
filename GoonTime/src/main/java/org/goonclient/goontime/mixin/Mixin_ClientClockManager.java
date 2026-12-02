package org.goonclient.goontime.mixin;

//? if >=26.1 {
import net.minecraft.client.ClientClockManager;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.goonclient.goontime.client.GoonTimeClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=26.3 {
@Mixin(ClientClockManager.ClientClockInstance.class)
//?} else {
/*@Mixin(ClientClockManager.class)
*///?}
public class Mixin_ClientClockManager {
    @ModifyReturnValue(method = /*? if >=26.3 {*/ "totalTicks" /*?} else {*/ /*"getTotalTicks" *//*?}*/, at = @At("RETURN"))
    private long goontime$overrideTicks(long ticks) {
        return GoonTimeClient.getShouldOverride() ? GoonTimeClient.adjustTicks(ticks) : ticks;
    }
}
//?} else {
/*import net.minecraft.SharedConstants;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SharedConstants.class)
public class Mixin_ClientClockManager {}
*///?}
