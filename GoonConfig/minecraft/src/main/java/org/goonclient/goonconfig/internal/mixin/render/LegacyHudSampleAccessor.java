package org.goonclient.goonconfig.internal.mixin.render;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.Window;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameGui.class)
public interface LegacyHudSampleAccessor {
    @Invoker("renderBossBars")
    void goonconfig$renderBossBars();

    @Invoker("renderScoreboardObjective")
    void goonconfig$renderScoreboardObjective(Objective objective, Window window);

    @Accessor("overlayMessage")
    String goonconfig$overlayMessage();

    @Accessor("overlayMessage")
    void goonconfig$setOverlayMessage(String message);

    @Accessor("overlayMessageCooldown")
    int goonconfig$overlayMessageCooldown();

    @Accessor("overlayMessageCooldown")
    void goonconfig$setOverlayMessageCooldown(int cooldown);

    @Accessor("overlayMessageTinted")
    boolean goonconfig$overlayMessageTinted();

    @Accessor("overlayMessageTinted")
    void goonconfig$setOverlayMessageTinted(boolean tinted);

    @Accessor("titleTime")
    int goonconfig$titleTime();

    @Accessor("titleTime")
    void goonconfig$setTitleTime(int time);

    @Accessor("title")
    String goonconfig$title();

    @Accessor("title")
    void goonconfig$setTitle(String title);

    @Accessor("subtitle")
    String goonconfig$subtitle();

    @Accessor("subtitle")
    void goonconfig$setSubtitle(String subtitle);

    @Accessor("titleFadeInTime")
    int goonconfig$titleFadeInTime();

    @Accessor("titleFadeInTime")
    void goonconfig$setTitleFadeInTime(int time);

    @Accessor("titleDuration")
    int goonconfig$titleDuration();

    @Accessor("titleDuration")
    void goonconfig$setTitleDuration(int time);

    @Accessor("titleFadeOutTime")
    int goonconfig$titleFadeOutTime();

    @Accessor("titleFadeOutTime")
    void goonconfig$setTitleFadeOutTime(int time);
}
*///?}
