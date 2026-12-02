package org.goonclient.goonweather.mixin.client;

//? if =1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import org.goonclient.goonweather.client.ClientWeatherManager;
import org.goonclient.goonweather.client.GoonWeatherConfig;
import org.spongepowered.asm.mixin.injection.At;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "dev.rdh.cera.modules.shaders.CeraShaderState")
public class Mixin_CeraShaderState {
    //? if =1.8.9 {
    /*@WrapOperation(method = "sampleWorld", remap = false, require = 0, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F", remap = true))
    private float modifyRainStrength(ClientLevel instance, float delta, Operation<Float> original) {
        if (GoonWeatherConfig.isEnabled()) {
            return ClientWeatherManager.getPrecipitationStrength(delta);
        }

        return original.call(instance, delta);
    }
    *///?}
}
