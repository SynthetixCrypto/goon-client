package dev.microcontrollers.droppeditemtweaks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.microcontrollers.droppeditemtweaks.duck.ItemClusterRenderStateDuck;
import dev.microcontrollers.droppeditemtweaks.config.DroppedItemTweaksConfig;
import net.minecraft.client.renderer.entity.state.ItemClusterRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemClusterRenderState.class)
public class ItemClusterRenderStateMixin implements ItemClusterRenderStateDuck {
    @Unique float droppeditemtweaks$scale;

    @ModifyReturnValue(method = "getRenderedAmount", at = @At("RETURN"))
    private static int forceStackAmount(int original, int stackCount) {
        return DroppedItemTweaksConfig.enabled && DroppedItemTweaksConfig.INSTANCE.dropStackCount != 0 ? Math.min(DroppedItemTweaksConfig.INSTANCE.dropStackCount, stackCount) : original;
    }

    @Inject(method = "extractItemGroupRenderState", at = @At("HEAD"))
    private void stealEntity(Entity entity, ItemStack stack, ItemModelResolver itemModelResolver, CallbackInfo ci) {
        float scale = DroppedItemTweaksConfig.INSTANCE.itemScale;
        if (DroppedItemTweaksConfig.enabled && DroppedItemTweaksConfig.INSTANCE.uhcOverlay != 0F && DroppedItemTweaksConfig.INSTANCE.uhcItemList.contains(stack.getItem().toString())) {
            scale = DroppedItemTweaksConfig.INSTANCE.uhcOverlay;
        }
        droppeditemtweaks$setScale(scale);
    }

    @Override
    public float droppeditemtweaks$getScale() {
        return droppeditemtweaks$scale;
    }

    @Override
    public void droppeditemtweaks$setScale(float scale) {
        droppeditemtweaks$scale = scale;
    }
}
