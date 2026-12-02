package org.goonclient.goonconfig.internal.mixin.render;

//? if > 1.8.9 {
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

//? if >= 26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}
//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

//? if >= 26.2 {
@Mixin(Hud.class)
//?} else
//@Mixin(Gui.class)
public interface HudSampleAccessor {
    @Accessor("bossOverlay")
    BossHealthOverlay goonconfig$bossOverlay();

    @Accessor("overlayMessageString")
    Component goonconfig$overlayMessage();

    @Accessor("overlayMessageString")
    void goonconfig$setOverlayMessage(Component message);

    @Accessor("overlayMessageTime")
    int goonconfig$overlayMessageTime();

    @Accessor("overlayMessageTime")
    void goonconfig$setOverlayMessageTime(int time);

    @Accessor("animateOverlayMessageColor")
    boolean goonconfig$animateOverlayMessage();

    @Accessor("animateOverlayMessageColor")
    void goonconfig$setAnimateOverlayMessage(boolean animate);

    @Accessor("title")
    Component goonconfig$title();

    @Accessor("title")
    void goonconfig$setTitle(Component title);

    @Accessor("subtitle")
    Component goonconfig$subtitle();

    @Accessor("subtitle")
    void goonconfig$setSubtitle(Component subtitle);

    @Accessor("titleTime")
    int goonconfig$titleTime();

    @Accessor("titleTime")
    void goonconfig$setTitleTime(int time);

    @Accessor("titleFadeInTime")
    int goonconfig$titleFadeIn();

    @Accessor("titleFadeInTime")
    void goonconfig$setTitleFadeIn(int time);

    @Accessor("titleStayTime")
    int goonconfig$titleStay();

    @Accessor("titleStayTime")
    void goonconfig$setTitleStay(int time);

    @Accessor("titleFadeOutTime")
    int goonconfig$titleFadeOut();

    @Accessor("titleFadeOutTime")
    void goonconfig$setTitleFadeOut(int time);

    //? if >= 26.1 {
    @Invoker("extractBossOverlay")
    void goonconfig$drawBossOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Invoker("extractOverlayMessage")
    void goonconfig$drawOverlayMessage(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Invoker("extractTitle")
    void goonconfig$drawTitle(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);

    @Invoker("displayScoreboardSidebar")
    void goonconfig$drawSidebar(GuiGraphicsExtractor graphics, Objective objective);
    //?} else {
    /*//? if >= 1.21.8 {
    @Invoker("renderBossOverlay")
    void goonconfig$drawBossOverlay(GuiGraphics graphics, DeltaTracker deltaTracker);
    //?}

    @Invoker("renderOverlayMessage")
    void goonconfig$drawOverlayMessage(GuiGraphics graphics, DeltaTracker deltaTracker);

    @Invoker("renderTitle")
    void goonconfig$drawTitle(GuiGraphics graphics, DeltaTracker deltaTracker);

    @Invoker("displayScoreboardSidebar")
    void goonconfig$drawSidebar(GuiGraphics graphics, Objective objective);
    *///?}
}
//?}
