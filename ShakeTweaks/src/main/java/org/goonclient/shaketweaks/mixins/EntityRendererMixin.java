package org.goonclient.shaketweaks.mixins;


import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.options.GameOptions;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import org.goonclient.shaketweaks.ShakeTweaks;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GameRenderer.class)
public class EntityRendererMixin {
    @Shadow
    private Minecraft minecraft;

    @Dynamic("OptiFine adds its own version of renderHand")
    @Redirect(
        method = {"renderItemInHand(FI)V", "renderItemInHand(FIZZZ)V", "func_78476_b"},
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;viewBobbing:Z", ordinal = 0, remap = true),
        remap = false
    )
    private boolean shaketweaks$mapBobbing(GameOptions instance) {
        return instance.viewBobbing && !shaketweaks$hasMap();
    }

    @Redirect(method = "setupCamera", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;viewBobbing:Z", ordinal = 0))
    private boolean shaketweaks$viewBobbing(GameOptions instance) {
        return instance.viewBobbing && !ShakeTweaks.config.removeViewBobbing;
    }

    @Unique
    private boolean shaketweaks$hasMap() {
        LocalClientPlayerEntity player = Minecraft.getInstance().player;
        if (!ShakeTweaks.config.mapBobbing || player == null) return false;
        ItemStack heldItem = player.getDisplayItemInHand();
        return heldItem != null && heldItem.getItem() instanceof FilledMapItem;
    }
}
