package org.goonclient.goonplus.mixin.client.access;

//? if > 1.8.9 {
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PackSelectionScreen.class)
public interface PackSelectionScreenAccessor {
    @Accessor("model")
    PackSelectionModel goonplus$model();

    @Accessor("packDir")
    Path goonplus$packDir();

    @Accessor("ticksToReload")
    long goonplus$ticksToReload();

    @Accessor("ticksToReload")
    void goonplus$setTicksToReload(long ticks);

    @Invoker("closeWatcher")
    void goonplus$closeWatcher();

    @Invoker("copyPacks")
    static void goonplus$copyPacks(Minecraft minecraft, List<Path> files, Path targetDir) {
        throw new AssertionError();
    }
}
//?}
