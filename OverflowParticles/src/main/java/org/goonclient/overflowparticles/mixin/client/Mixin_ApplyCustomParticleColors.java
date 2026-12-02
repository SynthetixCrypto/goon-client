package org.goonclient.overflowparticles.mixin.client;

//? if >1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.particle.SingleQuadParticle;
//?} else {
/*import net.minecraft.client.render.vertex.BufferBuilder;
import org.goonclient.overflowparticles.client.OverflowParticlesClient;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}
import net.minecraft.client.particle.Particle;
import org.goonclient.overflowparticles.client.config.ParticleConfig;
import org.goonclient.overflowparticles.client.config.PerParticleConfigManager;
import org.goonclient.overflowparticles.client.particles.VanillaParticles;
import org.goonclient.overflowparticles.client.utils.ParticleSpawner;
import org.goonclient.compose.render.GoonColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.ToIntFunction;

//? if >1.8.9 {
@Mixin(SingleQuadParticle.class)
//?} else {
/*@Mixin(BufferBuilder.class)
*///?}
public abstract class Mixin_ApplyCustomParticleColors {
    //? if =1.8.9 {
    /*@Inject(method = "color(FFFF)Lnet/minecraft/client/render/vertex/BufferBuilder;", at = @At("HEAD"), cancellable = true)
    private void overflowparticles$color(float red, float green, float blue, float alpha, CallbackInfoReturnable<BufferBuilder> cir) {
        if (!OverflowParticlesClient.isRendering()) {
            return;
        }

        Particle particle = OverflowParticlesClient.getRenderingEntity();
        cir.setReturnValue(this.color(
                (int) (overflowparticles$adjust(particle, red, GoonColor::getRed) * 255f),
                (int) (overflowparticles$adjust(particle, green, GoonColor::getGreen) * 255f),
                (int) (overflowparticles$adjust(particle, blue, GoonColor::getBlue) * 255f),
                (int) (overflowparticles$adjust(particle, alpha, GoonColor::getAlpha) * 255f)
        ));
    }

    @Shadow public abstract BufferBuilder color(int red, int green, int blue, int alpha);
    *///?} elif forge_like {
    /*@ModifyExpressionValue(method = "renderVertex", at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SingleQuadParticle;rCol:F"))
    private float overflowparticles$redirectRCol(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, GoonColor::getRed);
    }

    @ModifyExpressionValue(method = "renderVertex", at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SingleQuadParticle;gCol:F"))
    private float overflowparticles$redirectGCol(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, GoonColor::getGreen);
    }

    @ModifyExpressionValue(method = "renderVertex", at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SingleQuadParticle;bCol:F"))
    private float overflowparticles$redirectBCol(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, GoonColor::getBlue);
    }

    @ModifyExpressionValue(method = "renderVertex", at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/Particle;alpha:F"))
    private float overflowparticles$redirectAlpha(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, GoonColor::getAlpha);
    }
    *///?} else {
    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            //?} elif >=1.21.10 {
            /*method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            *///?} else {
            /*method = "renderVertex",
            *///?}
            at = @At(
                    value = "FIELD",
                        //? if >=1.20.1 {
                        target = "Lnet/minecraft/client/particle/SingleQuadParticle;rCol:F"
                        //?} else {
                        /*target = "Lnet/minecraft/client/particle/SingleQuadParticle;colorRed:F"
                        *///?}
            )
    )
    private float overflowparticles$redirectRCol(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, GoonColor::getRed);
    }

    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            //?} elif >=1.21.10 {
            /*method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            *///?} else {
            /*method = "renderVertex",
            *///?}
            at = @At(
                    value = "FIELD",
                        //? if >=1.20.1 {
                        target = "Lnet/minecraft/client/particle/SingleQuadParticle;gCol:F"
                        //?} else {
                        /*target = "Lnet/minecraft/client/particle/SingleQuadParticle;colorGreen:F"
                        *///?}
            )
    )
    private float overflowparticles$redirectGCol(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, GoonColor::getGreen);
    }

    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            //?} elif >=1.21.10 {
            /*method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            *///?} else {
            /*method = "renderVertex",
            *///?}
            at = @At(
                    value = "FIELD",
                        //? if >=1.20.1 {
                        target = "Lnet/minecraft/client/particle/SingleQuadParticle;bCol:F"
                        //?} else {
                        /*target = "Lnet/minecraft/client/particle/SingleQuadParticle;colorBlue:F"
                        *///?}
            )
    )
    private float overflowparticles$redirectBCol(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, GoonColor::getBlue);
    }

    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            //?} elif >=1.21.10 {
            /*method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            *///?} else {
            /*method = "renderVertex",
            *///?}
            at = @At(
                    value = "FIELD",
                        //? if >=1.20.1 {
                        target = "Lnet/minecraft/client/particle/SingleQuadParticle;alpha:F"
                        //?} else {
                        /*target = "Lnet/minecraft/client/particle/SingleQuadParticle;colorAlpha:F"
                        *///?}
            )
    )
    private float overflowparticles$redirectAlpha(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, GoonColor::getAlpha);
    }
    //?}

    @Unique
    private static float overflowparticles$adjust(Particle particle, float original, ToIntFunction<GoonColor> pick) {
        ParticleConfig config = PerParticleConfigManager.getConfig(particle);
        if (config == null || !config.getCustomColor() || config.getParticleType() == VanillaParticles.FOOTSTEP.getId()) {
            return original;
        }

        GoonColor color = config.getColor();
        int newColor = pick.applyAsInt(color);
        // System.out.println(ParticleRegistry.location(config.getParticleType()) + " | Original: " + original + ", New: " + newColor);
        return ParticleSpawner.color(newColor, original, config);
    }
}
