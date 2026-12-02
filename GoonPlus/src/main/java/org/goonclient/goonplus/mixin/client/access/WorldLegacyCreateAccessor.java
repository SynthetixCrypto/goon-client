package org.goonclient.goonplus.mixin.client.access;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.world.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(CreateWorldScreen.class)
public interface WorldLegacyCreateAccessor {
    @Accessor("parent")
    Screen goonplusParent();

    @Accessor("worldName")
    String goonplusWorldName();

    @Accessor("seed")
    String goonplusSeed();

    @Accessor("gameModeName")
    String goonplusGameModeName();

    @Accessor("structures")
    boolean goonplusStructures();

    @Accessor("allowCommands")
    boolean goonplusAllowCommands();

    @Accessor("generatorType")
    int goonplusGeneratorType();

    @Accessor("worldName")
    void goonplusSetWorldName(String value);

    @Accessor("seed")
    void goonplusSetSeed(String value);

    @Accessor("gameModeName")
    void goonplusSetGameModeName(String value);

    @Accessor("structures")
    void goonplusSetStructures(boolean value);

    @Accessor("allowCommands")
    void goonplusSetAllowCommands(boolean value);

    @Accessor("cheatsEnabled")
    void goonplusSetCheatsEnabled(boolean value);

    @Accessor("bonusChest")
    void goonplusSetBonusChest(boolean value);

    @Accessor("hardcore")
    void goonplusSetHardcore(boolean value);

    @Accessor("generatorType")
    void goonplusSetGeneratorType(int value);
}
*///?}
