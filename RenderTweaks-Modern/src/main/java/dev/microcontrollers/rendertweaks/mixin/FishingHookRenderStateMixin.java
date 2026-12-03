package dev.microcontrollers.rendertweaks.mixin;

import dev.microcontrollers.rendertweaks.hook.FishingHookRenderStateHook;
import net.minecraft.client.renderer.entity.state.FishingHookRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(FishingHookRenderState.class)
public class FishingHookRenderStateMixin implements FishingHookRenderStateHook {
    @Unique private boolean rendertweaks$hookedOnCamera;

    @Override
    public void rendertweaks$setHookedOnCamera(boolean hookedOnCamera) {
        rendertweaks$hookedOnCamera = hookedOnCamera;
    }

    @Override
    public boolean rendertweaks$isHookedOnCamera() {
        return rendertweaks$hookedOnCamera;
    }
}
