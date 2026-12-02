package org.goonclient.legacytweaks.mixins;

import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.model.ModelTransformations;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.model.block.BakedModel;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.goonclient.legacytweaks.LegacyTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("deprecation")
@Mixin(ItemRenderer.class)
public class RenderItemMixin {
    @Inject(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/ItemRenderer;renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/block/BakedModel;)V"))
    private void legacytweaks$flipItemAgain(ItemStack stack, BakedModel model, ModelTransformations.Type cameraTransformType, CallbackInfo ci) {
        if (LegacyTweaks.isRenderingItemInFirstPerson) {
            LegacyTweaks.isRenderingItemInFirstPerson = false;
        } else {
            return;
        }
        if (LegacyTweaks.config.leftHandInFirstPerson && !(stack.getItem().isWielded() || stack.getItem() instanceof BowItem)) {
            LegacyTweaks.isRenderingItemInFirstPerson = false;
            GlStateManager.scalef(-1, 1, 1);
            GL11.glFrontFace(GL11.GL_CCW);
        }
    }
}
