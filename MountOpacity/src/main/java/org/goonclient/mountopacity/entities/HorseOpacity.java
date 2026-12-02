package org.goonclient.mountopacity.entities;

import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import org.goonclient.mountopacity.MountOpacity;

public class HorseOpacity extends OpacityHelper {
    public HorseOpacity() {
        super(HorseBaseEntity.class, () -> MountOpacity.config.riddenHorseOpacity);
    }
}

