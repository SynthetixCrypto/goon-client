package org.goonclient.goonzoom.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import org.objectweb.asm.Opcodes;
import org.goonclient.goonzoom.GoonZoom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Shadow
	private Minecraft minecraft;

	@ModifyReturnValue(method = "getFov(FZ)F", at = @At("RETURN"))
	private float pz$zoom(float fov, float tickDelta, boolean fovChanged) {
		return GoonZoom.instance().zoomFov(fov, tickDelta, fovChanged, this.minecraft.worldRenderer);
	}

	@ModifyExpressionValue(method = {"render(FJ)V", "tick"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;smoothCamera:Z", opcode = Opcodes.GETFIELD))
	private boolean pz$useSmoothCam(boolean og) {
		return og || GoonZoom.instance().useCinematicCamera();
	}

	@ModifyExpressionValue(method = {"render(FJ)V", "tick"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;mouseSensitivity:F", opcode = Opcodes.GETFIELD))
	private float pz$relativeSensitivity(float og) {
		return GoonZoom.instance().relativeSensitivity(og);
	}

	@ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/SmoothUtil;smooth(FF)F"), index = 1)
	private float pz$cinematicSmoothness(float smoother) {
		return GoonZoom.instance().cinematicSmoothness(smoother);
	}

	@ModifyVariable(method = "applyViewBobbing", at = @At("STORE"), ordinal = 3)
	private float pz$relativeViewBobbing(float bob) {
		return GoonZoom.instance().relativeViewBobbing(bob);
	}

	@ModifyExpressionValue(method = "render(FJ)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;hideGui:Z", opcode = Opcodes.GETFIELD))
	private boolean pz$hideHud(boolean og) {
		return og || GoonZoom.instance().hideHud();
	}
}
