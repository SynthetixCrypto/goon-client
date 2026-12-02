package org.goonclient.legacytweaks.mixins;

import net.minecraft.entity.living.player.PlayerEntity;
import org.goonclient.legacytweaks.LegacyTweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(PlayerEntity.class)
public abstract class MixinEntityPlayer extends MixinEntity {
    @Shadow
    public double lastCapeZ;

    @Shadow
    public double capeX;

    @Shadow
    public double lastCapeX;

    @Shadow
    public double lastCapeY;

    @Shadow
    public double capeY;

    @Shadow
    public double capeZ;

    @ModifyVariable(method = "tick", ordinal = 3, at = @At("STORE"))
    public double legacyTweaks$replaceMaxClampValue(double original) {
        return LegacyTweaks.config.naturalCapes ? Double.MAX_VALUE : original;
    }

    @Override
    protected void legacyTweaks$overrideMethod(double x, double y, double z, float yaw, float pitch, CallbackInfo ci) {
        if (LegacyTweaks.config.naturalCapes) {
            this.lastCapeY = this.capeY = y;
            this.lastCapeZ = this.capeZ = z;
            this.lastCapeX = this.capeX = x;
        }

    }
}