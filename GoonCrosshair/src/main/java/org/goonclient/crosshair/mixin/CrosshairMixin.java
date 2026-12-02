package org.goonclient.crosshair.mixin;

//? if >=1.21 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.2 {
import net.minecraft.client.gui.Hud;
//?} else {
/*import net.minecraft.client.gui.Gui;
*///?}
//? if >=1.21.6 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//?} else if >=1.21.4 {
/*import java.util.function.Function;
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import org.goonclient.crosshair.render.AttackIndicatorRenderer;
import org.goonclient.crosshair.render.CrosshairRenderer;
import org.goonclient.crosshair.render.DebugCrosshairRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
    //? if >=26.2 {
    value = Hud.class,
    //?} else {
    /*value = Gui.class,
    *///?}
    priority = 1500
)
public abstract class CrosshairMixin {

    @Unique
    private static final String CROSSHAIR_METHOD =
        //? if >=26 {
        "extractCrosshair";
        //?} else {
        /*"renderCrosshair";
        *///?}

    @Unique
    private static final String BLIT_SPRITE =
        //? if >=1.21.11 {
        "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V";
        //?} else if >=1.21.6 {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIII)V";
        *///?} else if >=1.21.4 {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V";
        *///?} else {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V";
        *///?}

    @Unique
    private static final String BLIT_SPRITE_REGION =
        //? if >=1.21.11 {
        "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V";
        //?} else if >=1.21.6 {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V";
        *///?} else if >=1.21.4 {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V";
        *///?} else {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V";
        *///?}

    @Unique
    private static final int BLIT_Y =
        //? if >=1.21.4 {
        3;
        //?} else {
        /*2;
        *///?}

    @Unique
    private boolean gooncrosshair$spriteReached;

    //? if >=1.21.11 {
    @ModifyExpressionValue(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled(Lnet/minecraft/resources/Identifier;)Z"))
    private boolean gooncrosshair$keepSpriteBranch(boolean debug) {
        return debug && !DebugCrosshairRenderer.INSTANCE.customized();
    }
    //?} else if >=1.21.10 {
    /*@ModifyExpressionValue(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;isCurrentlyEnabled(Lnet/minecraft/resources/ResourceLocation;)Z"))
    private boolean gooncrosshair$keepSpriteBranch(boolean debug) {
        return debug && !DebugCrosshairRenderer.INSTANCE.customized();
    }
    *///?}

    @WrapWithCondition(
        method =
        //? if >=26 {
        "extractCrosshair"
        //?} else {
        /*"renderCrosshair"
        *///?}
        , at = @At(value = "INVOKE", ordinal = 0, target =
        //? if >=1.21.11 {
        "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"
        //?} else if >=1.21.6 {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;Lnet/minecraft/resources/ResourceLocation;IIII)V"
        *///?} else if >=1.21.4 {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Ljava/util/function/Function;Lnet/minecraft/resources/ResourceLocation;IIII)V"
        *///?} else {
        /*"Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/resources/ResourceLocation;IIII)V"
        *///?}
        ))
    private boolean gooncrosshair$replaceSprite(
        GuiGraphicsExtractor graphics,
        //? if >=1.21.6 {
        RenderPipeline pipeline,
        //?} else if >=1.21.4 {
        /*Function<?, ?> renderType,
        *///?}
        //? if >=1.21.11 {
        Identifier sprite,
        //?} else {
        /*ResourceLocation sprite,
        *///?}
        int x, int y, int width, int height) {
        gooncrosshair$spriteReached = true;
        return !CrosshairRenderer.INSTANCE.render(graphics, true);
    }

    @WrapWithCondition(method = CROSSHAIR_METHOD, at = {
        @At(value = "INVOKE", target = BLIT_SPRITE, ordinal = 1),
        @At(value = "INVOKE", target = BLIT_SPRITE, ordinal = 2),
    })
    private boolean gooncrosshair$hideVanillaAttackIndicator(
        GuiGraphicsExtractor graphics,
        //? if >=1.21.6 {
        RenderPipeline pipeline,
        //?} else if >=1.21.4 {
        /*Function<?, ?> renderType,
        *///?}
        //? if >=1.21.11 {
        Identifier sprite,
        //?} else {
        /*ResourceLocation sprite,
        *///?}
        int x, int y, int width, int height) {
        return !AttackIndicatorRenderer.INSTANCE.replacesVanilla();
    }

    @WrapWithCondition(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = BLIT_SPRITE_REGION))
    private boolean gooncrosshair$hideVanillaAttackIndicatorProgress(
        GuiGraphicsExtractor graphics,
        //? if >=1.21.6 {
        RenderPipeline pipeline,
        //?} else if >=1.21.4 {
        /*Function<?, ?> renderType,
        *///?}
        //? if >=1.21.11 {
        Identifier sprite,
        //?} else {
        /*ResourceLocation sprite,
        *///?}
        int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        return !AttackIndicatorRenderer.INSTANCE.replacesVanilla();
    }

    @ModifyArg(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = BLIT_SPRITE, ordinal = 1), index = BLIT_Y)
    private int gooncrosshair$moveAttackIndicator(int y) {
        return CrosshairRenderer.INSTANCE.attackIndicatorY(y);
    }

    @ModifyArg(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = BLIT_SPRITE, ordinal = 2), index = BLIT_Y)
    private int gooncrosshair$moveAttackIndicatorBackground(int y) {
        return CrosshairRenderer.INSTANCE.attackIndicatorY(y);
    }

    @ModifyArg(method = CROSSHAIR_METHOD, at = @At(value = "INVOKE", target = BLIT_SPRITE_REGION), index = BLIT_Y + 4)
    private int gooncrosshair$moveAttackIndicatorProgress(int y) {
        return CrosshairRenderer.INSTANCE.attackIndicatorY(y);
    }

    @WrapMethod(method = CROSSHAIR_METHOD)
    private void gooncrosshair$drawWhenVanillaHides(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, Operation<Void> original) {
        original.call(graphics, deltaTracker);
        if (gooncrosshair$spriteReached) AttackIndicatorRenderer.INSTANCE.render(graphics);
        else CrosshairRenderer.INSTANCE.render(graphics, false);
        gooncrosshair$spriteReached = false;
        DebugCrosshairRenderer.INSTANCE.render(graphics, deltaTracker.getGameTimeDeltaPartialTick(true));
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.Window;
import org.goonclient.crosshair.render.CrosshairRenderer;
import org.goonclient.crosshair.render.DebugCrosshairRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameGui.class)
public abstract class CrosshairMixin {

    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;hasCrosshair()Z"))
    private boolean gooncrosshair$replaceCrosshair(GameGui gui, Operation<Boolean> operation) {
        boolean original = operation.call(gui);
        Minecraft minecraft = Minecraft.getInstance();
        Window window = new Window(minecraft);
        DebugCrosshairRenderer.INSTANCE.render(window, ((MinecraftAccessor) minecraft).getTimer().partialTick);
        return !CrosshairRenderer.INSTANCE.render(window, original) && original;
    }

    @ModifyExpressionValue(method = "hasCrosshair", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;debugEnabled:Z"))
    private boolean gooncrosshair$keepCrosshair(boolean debug) {
        return debug && !DebugCrosshairRenderer.INSTANCE.customized();
    }
}
*///?}
