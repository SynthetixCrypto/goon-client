package org.goonclient.goonweather.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
//? if >=1.21.10 {
import net.minecraft.client.renderer.SkyRenderer;
//?} elif >1.8.9 {
/*import net.minecraft.client.renderer.LevelRenderer;
*///?} else
/*import net.minecraft.client.render.world.WorldRenderer;*/
import org.goonclient.goonweather.client.ClientWeatherManager;
import org.goonclient.goonweather.client.GoonWeatherConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >=1.21.10 {
@Mixin(SkyRenderer.class)
//?} elif >1.8.9 {
/*@Mixin(LevelRenderer.class)
*///?} else
/*@Mixin(WorldRenderer.class)*/
public class Mixin_HideCelestialBodies {
    @WrapOperation(method = /*? if >=1.21.10 {*/ "extractRenderState" /*?} else if >=1.21.4 {*/ /*"method_62215" *//*?} else {*//* "renderSky" *//*?}*/, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"))
    private float modifyRainStrength(ClientLevel instance, float delta, Operation<Float> original) {
        if (GoonWeatherConfig.isEnabled()) {
            return ClientWeatherManager.getPrecipitationStrength(delta);
        }

        return original.call(instance, delta);
    }
}
