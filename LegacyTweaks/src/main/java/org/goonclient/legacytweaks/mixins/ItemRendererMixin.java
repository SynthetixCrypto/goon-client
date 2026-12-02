package org.goonclient.legacytweaks.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.item.FilledMapItem;
import org.goonclient.legacytweaks.LegacyTweaks;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemRendererMixin {
    @Shadow @Final private Minecraft minecraft;

    // I have no clue (untested) but this might not work with optifine?
    // that's a bridge for a later version of myself to cross probably
    @Inject(method = "renderInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;pushMatrix()V", shift = At.Shift.AFTER))
    private void flipHand(float partialTicks, CallbackInfo ci) {
        if (LegacyTweaks.config.leftHandInFirstPerson) {
            // maps are held with 2 hands
            if (this.minecraft.player.getDisplayItemInHand() != null && this.minecraft.player.getDisplayItemInHand().getItem() instanceof FilledMapItem) return;

            GlStateManager.scalef(-1, 1, 1);
            GlStateManager.disableCull();
        }
    }
}
