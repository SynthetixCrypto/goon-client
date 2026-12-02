package org.goonclient.goonplus.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Camera.class)
public interface CameraAccessor {
    @Accessor("position")
    void goonplus$setPosition(Vec3 position);

    @Accessor("eyeHeight")
    void goonplus$setEyeHeight(float eyeHeight);

    @Accessor("eyeHeightOld")
    void goonplus$setEyeHeightOld(float eyeHeightOld);
}
//?}
