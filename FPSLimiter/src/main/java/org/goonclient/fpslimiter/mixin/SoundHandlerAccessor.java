package org.goonclient.fpslimiter.mixin;

import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.client.sound.system.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SoundEngine.class)
public interface SoundHandlerAccessor {
    @Accessor("sndManager")
    SoundEngine getSoundManager();
}
