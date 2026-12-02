package org.goonclient.mountopacity.entities;

import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import org.goonclient.mountopacity.MountOpacity;

public class PigOpacity extends OpacityHelper {
    public PigOpacity() {
        super(PigEntity.class, () -> MountOpacity.config.riddenPigOpacity);
    }
}
