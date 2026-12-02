package org.goonclient.goonplus.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import java.util.List;

@Mixin(AbstractSelectionList.class)
public interface AbstractSelectionListAccessor {
    @Accessor("children")
    List<?> goonplus$children();

    //? if < 1.21.10 {
    /*@Accessor("itemHeight")
    int goonplus$entryHeight();
    *///?} else {
    @Accessor("defaultEntryHeight")
    int goonplus$entryHeight();

    @Invoker("swap")
    void goonplus$swap(int from, int to);
    //?}
}
//?}
