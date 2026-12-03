package dev.microcontrollers.rendertweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.microcontrollers.rendertweaks.HideFoliage;
import dev.microcontrollers.rendertweaks.config.RenderTweaksConfig;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.class)
public class BlockBehaviourMixin {
    @ModifyReturnValue(method = "getRenderShape", at = @At("RETURN"))
    private static RenderShape hideFoliage(RenderShape original, BlockState state) {
        if (!RenderTweaksConfig.enabled || !RenderTweaksConfig.disableFoliage) return original;
        if (HideFoliage.GRASS.contains(state.getBlock())) return RenderShape.INVISIBLE;
        return original;
    }
}
