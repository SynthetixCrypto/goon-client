package org.goonclient.droppeditemtweaks.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import org.goonclient.droppeditemtweaks.DroppedItemTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(ItemEntityRenderer.class)
public class RenderEntityItemMixin {
    // Vanilla has no Forge shouldBob(): the bob height is the only MathHelper.sin call in applyItemBobbing.
    @ModifyExpressionValue(method = "applyItemBobbing", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/math/MathHelper;sin(F)F"))
    private float dit$checkOption(float original) {
        return DroppedItemTweaks.config.staticItems ? 0F : original;
    }

    @ModifyReturnValue(method = "applyItemBobbing", at = @At("RETURN"))
    private int dit$changeStackType(int original) {
        int amount = DroppedItemTweaks.config.droppedStackItemCount;
        return amount != 0 ? Math.min(amount, original) : original;
    }

    @ModifyArgs(method = "applyItemBobbing", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;rotatef(FFFF)V"))
    private void dit$preventItemSpinning(Args args) {
        if (DroppedItemTweaks.config.preventItemSpinning) {
            args.set(0, 0F);
        }
    }
}
