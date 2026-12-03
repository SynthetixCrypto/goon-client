package team.creative.creativecore.common.util.type.list;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SortingBlockList {

    private final Set<Block> blocks = new HashSet<>();

    public SortingBlockList add(Block block) {
        blocks.add(block);
        return this;
    }

    public boolean is(BlockState state) {
        return blocks.contains(state.getBlock());
    }
}
