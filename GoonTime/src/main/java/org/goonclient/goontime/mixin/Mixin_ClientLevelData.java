package org.goonclient.goontime.mixin;

//? if < 26.1 {
/*import net.minecraft.client.multiplayer.ClientLevel;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import org.goonclient.goontime.client.GoonTimeClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if = 1.8.9 {
/^import net.minecraft.client.Minecraft;
import net.minecraft.world.WorldData;
^///?}

//~ if = 1.8.9 'ClientLevel.ClientLevelData' -> 'WorldData'
@Mixin(ClientLevel.ClientLevelData.class)
public class Mixin_ClientLevelData {
    @ModifyReturnValue(method = "getDayTime", at = @At("RETURN"))
    private long goontime$overrideDayTime(long ticks) {
        //? if = 1.8.9
        //if (Minecraft.getInstance().world == null || Minecraft.getInstance().world.getData() != (Object) this) return ticks;
        return GoonTimeClient.getShouldOverride() ? GoonTimeClient.adjustTicks(ticks) : ticks;
    }
}
*///?} else {
import net.minecraft.SharedConstants;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SharedConstants.class)
public class Mixin_ClientLevelData {}
//?}
