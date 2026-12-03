package dev.microcontrollers.itemphysicliteconfig.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.microcontrollers.itemphysicliteconfig.config.TheConfig;
//? if >=1.21.10 {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?} else
//import net.minecraft.client.renderer.MultiBufferSource;
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} elif >=1.21.10
/*import net.minecraft.client.renderer.state.CameraRenderState;*/
//? if >=1.21.4 {
import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;
//?} else {
/*import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.item.ItemEntity;
*///?}
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import team.creative.itemphysiclite.ItemPhysicLite;

@Mixin(ItemPhysicLite.class)
public class ItemPhysicLiteMixin {
    //? if >=1.21.10 {
    @WrapMethod(method = "submit")
    private static boolean shouldSubmit(ItemEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, RandomSource rand, Operation<Boolean> original) {
        return TheConfig.enabled ? original.call(state, pose, collector, camera, rand) : false;
    }
    //?} elif >=1.21.4 {
    /*@WrapMethod(method = "render")
    private static boolean shouldRender(ItemEntityRenderState state, PoseStack pose, MultiBufferSource buffers, int light, RandomSource rand, Operation<Boolean> original) {
        return TheConfig.enabled ? original.call(state, pose, buffers, light, rand) : false;
    }
    *///?} else {
    /*@WrapMethod(method = "render")
    private static boolean shouldRender(ItemEntity entity, float partialTicks, float rotation, PoseStack pose, MultiBufferSource buffers, int light, ItemRenderer renderer, RandomSource rand, Operation<Boolean> original) {
        return TheConfig.enabled ? original.call(entity, partialTicks, rotation, pose, buffers, light, renderer, rand) : false;
    }
    *///?}
}
