package team.creative.creativecore.common.util.type.list;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SortingList {
    public boolean isWhitelist;

    public SortingList(boolean isWhitelist) {
        this.isWhitelist = isWhitelist;
    }

    //? if >=1.21.4 {
    public boolean canPass(Level level, ItemStack stack) {
        return !isWhitelist;
    }
    //?} else {
    /*public boolean canPass(ItemStack stack) {
        return !isWhitelist;
    }
    *///?}
}
