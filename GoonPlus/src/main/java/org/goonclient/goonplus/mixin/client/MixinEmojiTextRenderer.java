package org.goonclient.goonplus.mixin.client;

//? if = 1.8.9 {
/*import net.minecraft.client.render.TextRenderer;
import org.goonclient.goonplus.client.GoonPlusBadge;
import org.goonclient.goonplus.client.emoji.EmojiFont;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TextRenderer.class)
public abstract class MixinEmojiTextRenderer {
    @Shadow private float x;
    @Shadow private float y;
    @Shadow private float a;

    @Unique private boolean goonplus$shadowLayer;

    @Inject(method = "drawLayer(Ljava/lang/String;Z)V", at = @At("HEAD"))
    private void goonplus$trackShadow(String text, boolean shadow, CallbackInfo ci) {
        goonplus$shadowLayer = shadow;
    }

    @Inject(method = "drawGlyph", at = @At("HEAD"), cancellable = true)
    private void goonplus$drawEmoji(char chr, boolean italic, CallbackInfoReturnable<Float> cir) {
        if (chr == GoonPlusBadge.LEGACY_CHAR) {
            if (!goonplus$shadowLayer) GoonPlusBadge.drawInline(x, y, a);
            cir.setReturnValue((float) GoonPlusBadge.LEGACY_CHAR_ADVANCE);
            return;
        }
        if (chr == GoonPlusBadge.LEGACY_GAP) {
            cir.setReturnValue((float) GoonPlusBadge.LEGACY_GAP_ADVANCE);
            return;
        }
        int index = EmojiFont.legacyIndex(chr);
        if (index < 0) return;
        if (!goonplus$shadowLayer) EmojiFont.drawLegacy(index, x, y, a);
        cir.setReturnValue(EmojiFont.LEGACY_ADVANCE);
    }

    @Inject(method = "getWidth(C)I", at = @At("HEAD"), cancellable = true)
    private void goonplus$emojiWidth(char chr, CallbackInfoReturnable<Integer> cir) {
        if (chr == GoonPlusBadge.LEGACY_CHAR) cir.setReturnValue(GoonPlusBadge.LEGACY_CHAR_ADVANCE);
        else if (chr == GoonPlusBadge.LEGACY_GAP) cir.setReturnValue(GoonPlusBadge.LEGACY_GAP_ADVANCE);
        else if (EmojiFont.legacyIndex(chr) >= 0) cir.setReturnValue((int) EmojiFont.LEGACY_ADVANCE);
    }
}
*///?}
