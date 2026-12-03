package org.codeberg.chromatic.countdown.mixin;

//? if 1.8.9 {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import org.spongepowered.asm.mixin.injection.At;
*///?} elif <1.21.4 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.Font;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import org.spongepowered.asm.mixin.injection.At;
*///?}
//? if 1.8.9 {
/*import net.minecraft.client.render.entity.EntityRenderer;
*///?} else
import net.minecraft.client.renderer.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {

    //? if 1.8.9 {
    /*@WrapWithCondition(
            method = "renderNameTag(Lnet/minecraft/entity/Entity;Ljava/lang/String;DDDI)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;disableDepthTest()V"
            )
    )
    private boolean keepDepthForTnt(@Local(argsOnly = true) Entity entity) {
        return !(entity instanceof PrimedTntEntity);
    }
    *///?} elif <1.21.4 {
    /*@ModifyExpressionValue(
            method = "renderNameTag(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IF)V",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/Font$DisplayMode;SEE_THROUGH:Lnet/minecraft/client/gui/Font$DisplayMode;"
            )
    )
    private Font.DisplayMode keepDepthForTnt(Font.DisplayMode mode, @Local(argsOnly = true) Entity entity) {
        return entity instanceof PrimedTnt ? Font.DisplayMode.NORMAL : mode;
    }
    *///?}

}
