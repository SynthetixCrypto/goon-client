package org.goonclient.goonplus.mixin.compat.argentum;

//? if = 1.8.9 {
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.goonclient.goonplus.client.GoonPlusBadge;
import org.goonclient.goonplus.client.emoji.EmojiFont;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Argentum tints every glyph with the text color; draw the badge and emoji untinted and without a shadow,
// matching the vanilla TextRenderer path
@Pseudo
@Mixin(targets = "dev.rdh.argentum.impl.render.gui.TextBatcher", remap = false)
public abstract class MixinTextBatcher {
    @Unique private boolean goonplus$colorGlyph;
    @Unique private boolean goonplus$untint;

    @ModifyArg(
        method = "layout",
        at = @At(value = "INVOKE", target = "Ldev/rdh/argentum/impl/render/gui/font/FontSet;glyph(IZ)Ldev/rdh/argentum/impl/render/gui/font/Glyph;"),
        index = 0,
        require = 0
    )
    private int goonplus$trackGlyph(int codepoint) {
        goonplus$colorGlyph = codepoint <= Character.MAX_VALUE
            && (codepoint == GoonPlusBadge.LEGACY_CHAR || EmojiFont.legacyIndex((char) codepoint) >= 0);
        goonplus$untint = false;
        return codepoint;
    }

    @ModifyExpressionValue(
        method = "layout",
        at = @At(value = "INVOKE", target = "Ldev/rdh/argentum/impl/render/gui/font/Glyph;visible()Z"),
        require = 0
    )
    private boolean goonplus$skipShadow(boolean visible, @Local(argsOnly = true, ordinal = 0) boolean shadow) {
        if (!goonplus$colorGlyph) return visible;
        goonplus$untint = !shadow;
        return visible && !shadow;
    }

    @ModifyArg(method = "layout", at = @At(value = "INVOKE", target = "Ldev/rdh/argentum/impl/render/gui/TextBatcher;decoration"), index = 0, require = 0)
    private float goonplus$tintDecoration(float x) {
        goonplus$untint = false;
        return x;
    }

    @ModifyArg(method = "vertex", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/BufferBuilder;color(FFFF)Lnet/minecraft/client/render/vertex/BufferBuilder;", remap = true), index = 0, require = 0)
    private float goonplus$red(float red) {
        return goonplus$untint ? 1.0F : red;
    }

    @ModifyArg(method = "vertex", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/BufferBuilder;color(FFFF)Lnet/minecraft/client/render/vertex/BufferBuilder;", remap = true), index = 1, require = 0)
    private float goonplus$green(float green) {
        return goonplus$untint ? 1.0F : green;
    }

    @ModifyArg(method = "vertex", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/BufferBuilder;color(FFFF)Lnet/minecraft/client/render/vertex/BufferBuilder;", remap = true), index = 2, require = 0)
    private float goonplus$blue(float blue) {
        return goonplus$untint ? 1.0F : blue;
    }
}
*///?}
