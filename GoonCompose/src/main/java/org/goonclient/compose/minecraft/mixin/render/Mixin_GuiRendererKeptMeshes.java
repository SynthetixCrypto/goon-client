package org.goonclient.compose.minecraft.mixin.render;

//? if >= 1.21.11 {
import com.mojang.blaze3d.pipeline.RenderTarget;
//? if < 26.2 {
/*import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
*///?}
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
//?} else
//import net.minecraft.client.gui.render.state.GuiElementRenderState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.goonclient.compose.minecraft.compat.GnetumCompat;
import org.goonclient.compose.minecraft.render.GpuBackend;
import org.goonclient.compose.minecraft.render.blaze.BitmapTextures;
import org.goonclient.compose.minecraft.render.blaze.KeptMeshScissor;
import org.goonclient.compose.minecraft.render.blaze.KeptMeshes;
import org.goonclient.compose.minecraft.render.blaze.LiquidGlass;
import org.goonclient.compose.minecraft.render.GuiTargetRedirect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Supplier;

@Mixin(GuiRenderer.class)
public class Mixin_GuiRendererKeptMeshes implements KeptMeshScissor {
    @Shadow @Final private List<?> draws;
    @Unique private static int gooncompose$renderDepth;
    @Unique private static boolean gooncompose$detachedPrepare;

    @Shadow
    private void enableScissor(ScreenRectangle area, RenderPass pass) {
        throw new AssertionError();
    }

    //? if >= 26.2 {
    @Inject(method = "addElementToMesh", at = @At("TAIL"))
    private void gooncompose$noteKept(GuiElementRenderState element, CallbackInfo ci) {
        if (!KeptMeshes.submitted) return;
        Object draw = draws.get(draws.size() - 1);
        KeptMeshes.added(draw, element);
        LiquidGlass.added(draw, element);
    }

    @Inject(method = "executeDraw", at = @At("HEAD"), cancellable = true)
    private void gooncompose$drawKept(@Coerce Object draw, RenderPass pass, CallbackInfo ci) {
        if (KeptMeshes.execute(draw, pass, this)) ci.cancel();
    }
    //?} else {
    /*@Shadow @Final private List<?> meshesToDraw;

    @Inject(method = "addElementToMesh", at = @At("TAIL"))
    private void gooncompose$noteKept(GuiElementRenderState element, CallbackInfo ci) {
        if (!KeptMeshes.submitted) return;
        KeptMeshes.added(meshesToDraw.size(), element);
        LiquidGlass.added(meshesToDraw.size(), element);
    }

    @Inject(method = "recordDraws", at = @At("TAIL"))
    private void gooncompose$bindKept(CallbackInfo ci) {
        KeptMeshes.recorded(draws);
        LiquidGlass.recorded(draws);
    }

    @Inject(method = "executeDraw", at = @At("HEAD"), cancellable = true)
    private void gooncompose$drawKept(@Coerce Object draw, RenderPass pass, @Coerce Object indexBuffer, @Coerce Object indexType, CallbackInfo ci) {
        if (!KeptMeshes.execute(draw, pass, this)) return;
        if (GpuBackend.isVulkanMod()) pass.setIndexBuffer(null, null);
        ci.cancel();
    }
    *///?}

    //? if >= 26.2 {
    @WrapMethod(method = "executeDrawRange")
    private void gooncompose$splitForGlass(Supplier<String> label, RenderTarget mainRenderTarget, GpuBufferSlice dynamicTransforms, int startIndex, int endIndex, Operation<Void> original) {
        if (!LiquidGlass.has(draws, startIndex, endIndex)) {
            original.call(label, mainRenderTarget, dynamicTransforms, startIndex, endIndex);
            return;
        }
        LiquidGlass.split(draws, startIndex, endIndex, mainRenderTarget, (from, to) -> original.call(label, mainRenderTarget, dynamicTransforms, from, to));
    }
    //?} else {
    /*@WrapMethod(method = "executeDrawRange")
    private void gooncompose$splitForGlass(Supplier<String> label, RenderTarget mainRenderTarget, GpuBufferSlice fogBuffer, GpuBufferSlice dynamicTransforms, GpuBuffer indexBuffer, VertexFormat.IndexType indexType, int startIndex, int endIndex, Operation<Void> original) {
        if (!LiquidGlass.has(draws, startIndex, endIndex)) {
            original.call(label, mainRenderTarget, fogBuffer, dynamicTransforms, indexBuffer, indexType, startIndex, endIndex);
            return;
        }
        LiquidGlass.split(draws, startIndex, endIndex, mainRenderTarget, (from, to) -> original.call(label, mainRenderTarget, fogBuffer, dynamicTransforms, indexBuffer, indexType, from, to));
    }
    *///?}

    @Override
    public void gooncompose$enableScissor(ScreenRectangle area, RenderPass pass) {
        enableScissor(area, pass);
    }

    @Inject(method = "prepare", at = @At("HEAD"))
    private void gooncompose$notePrepare(CallbackInfo ci) {
        if (gooncompose$renderDepth == 0) gooncompose$detachedPrepare = true;
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void gooncompose$beginFrame(CallbackInfo ci) {
        if (gooncompose$detachedPrepare) {
            gooncompose$detachedPrepare = false;
            KeptMeshes.endFrame(false);
        }
        gooncompose$renderDepth++;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void gooncompose$endFrame(CallbackInfo ci) {
        gooncompose$renderDepth--;
        KeptMeshes.endFrame(!GnetumCompat.isFlushing());
        if (GuiTargetRedirect.target == null) BitmapTextures.endFrame();
        LiquidGlass.endFrame();
    }
}
//?}
