package org.goonclient.goonweather.mixin.client;

//? if >=26.2 {
import net.minecraft.client.multiplayer.ClientLevel;
//?} else if >=1.21.4 {
/*import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.server.level.ParticleStatus;
*///?} elif >1.8.9 {
/*import net.minecraft.client.renderer.LevelRenderer;
*///?} else {
/*import net.minecraft.client.render.GameRenderer;
*///?}
import org.goonclient.goonweather.client.ClientWeatherManager;
import org.goonclient.goonweather.client.GoonWeatherConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.2 {
@Mixin(ClientLevel.class)
//?} else if >=1.21.4 {
/*@Mixin(WeatherEffectRenderer.class)
*///?} elif >1.8.9 {
/*@Mixin(LevelRenderer.class)
*///?} else
//@Mixin(GameRenderer.class)
public class Mixin_CancelGroundParticles {
    @Inject(method = /*? if >=26.2 {*/ "tickWeatherEffects" /*?} else if >=1.21.4 {*/ /*"tickRainParticles" *//*?} else {*/ /*"tickRain" *//*?}*/, at = @At("HEAD"), cancellable = true)
    private void cancelGroundParticles(/*? if >=1.21.4 <26.2 {*/ /*ClientLevel clientLevel, Camera camera, int m, ParticleStatus particleStatus, *//*?}*/ /*? if >=1.21.11 <26.2 {*/ /*int j, *//*?}*/ CallbackInfo ci) {
        if (GoonWeatherConfig.isEnabled() && (!ClientWeatherManager.isRainy() || ClientWeatherManager.isSnowy())) {
            ci.cancel();
        }
    }
}
