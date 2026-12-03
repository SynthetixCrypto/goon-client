package dev.microcontrollers.rendertweaks.mixin;

import dev.microcontrollers.rendertweaks.config.RenderTweaksConfig;
import net.minecraft.client.renderer.WorldBorderRenderer;
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.Vec3;
import org.goonclient.compose.render.GoonColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldBorderRenderer.class)
public class WorldBorderRendererMixin {
    @Inject(method = "extract", at = @At(value = "RETURN"))
    private void changeWorldBorderColor(WorldBorder border, float deltaPartialTick, Vec3 cameraPos, double renderDistance, WorldBorderRenderState state, CallbackInfo ci) {
        if (!RenderTweaksConfig.enabled || state.alpha <= 0.0) return; // prevents rendering world border when it should be culled
        switch (border.getStatus().name()) {
            case "STATIONARY": {
                if (RenderTweaksConfig.disableWorldBorderStationary || RenderTweaksConfig.worldBorderStationaryColor.getAlpha() == 0) {
                    state.alpha = 0.0;
                    return;
                }
                GoonColor color = RenderTweaksConfig.worldBorderStationaryColor;
                state.tint = color.getArgb();
                state.alpha *= color.getAlpha() / 255F;
                break;
            }
            case "SHRINKING": {
                if (RenderTweaksConfig.disableWorldBorderShrinking || RenderTweaksConfig.worldBorderShrinkingColor.getAlpha() == 0) {
                    state.alpha = 0.0;
                    return;
                }
                GoonColor color = RenderTweaksConfig.worldBorderShrinkingColor;
                state.tint = color.getArgb();
                state.alpha *= color.getAlpha() / 255F;
                break;
            }
            case "GROWING": {
                if (RenderTweaksConfig.disableWorldBorderGrowing || RenderTweaksConfig.worldBorderGrowingColor.getAlpha() == 0) {
                    state.alpha = 0.0;
                    return;
                }
                GoonColor color = RenderTweaksConfig.worldBorderGrowingColor;
                state.tint = color.getArgb();
                state.alpha *= color.getAlpha() / 255F;
            }
        }
    }
}
