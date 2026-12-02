package org.goonclient.goonplus.mixin.client.access;

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.world.level.WorldDataConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CreateWorldScreen.class)
public interface WorldCreateScreenAccessor {
    @Accessor("recreated")
    boolean goonplusRecreated();

    @Invoker("onCreate")
    void goonplusOnCreate();

    @Invoker("openDataPackSelectionScreen")
    void goonplusOpenDataPacks(WorldDataConfiguration configuration);

    @Invoker("openExperimentsScreen")
    void goonplusOpenExperiments(WorldDataConfiguration configuration);
}
//?}
