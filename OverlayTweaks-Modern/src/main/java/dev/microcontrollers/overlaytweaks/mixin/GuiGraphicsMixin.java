package dev.microcontrollers.overlaytweaks.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.microcontrollers.overlaytweaks.config.OverlayTweaksConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsMixin {
    @Definition(id = "fill", method = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;IIIII)V")
    @Expression("this.fill(?, ?, ?, ?, ?, @(2147483647))")
    @ModifyExpressionValue(method = "itemCooldown", at = @At("MIXINEXTRAS:EXPRESSION"))
    private int changeItemCooldownColor(int color) {
        return OverlayTweaksConfig.enabled ? OverlayTweaksConfig.itemCooldownColor.getArgb() : color;
    }
}
