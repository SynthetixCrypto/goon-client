package dev.microcontrollers.rendertweaks;

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class HideFoliage {
    public static final ReferenceOpenHashSet<Block> GRASS = ReferenceOpenHashSet.of(
        Blocks.SHORT_GRASS, Blocks.TALL_GRASS,
        Blocks.SHORT_DRY_GRASS, Blocks.TALL_DRY_GRASS,
        Blocks.FERN, Blocks.LARGE_FERN,
        Blocks.BUSH, Blocks.DEAD_BUSH, Blocks.FIREFLY_BUSH,
        Blocks.SEAGRASS, Blocks.TALL_SEAGRASS
    );
}
