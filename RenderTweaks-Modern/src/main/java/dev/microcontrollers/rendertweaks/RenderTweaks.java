package dev.microcontrollers.rendertweaks;

import dev.kikugie.fletching_table.annotation.fabric.Entrypoint;
import dev.microcontrollers.rendertweaks.config.RenderTweaksConfig;
import net.fabricmc.api.ModInitializer;

@Entrypoint
public class RenderTweaks implements ModInitializer {
	@Override
	public void onInitialize() {
		RenderTweaksConfig.INSTANCE.preload();
	}
}
