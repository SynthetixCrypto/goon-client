package org.goonclient.compose.minecraft.mixin.compat;

//? if >= 26.2 {
import java.lang.reflect.Field;
import net.minecraft.client.gui.render.GuiRenderer;
import org.goonclient.compose.minecraft.render.GuiTargetRedirect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiRenderer.class, priority = 1100)
public class Mixin_ImmediatelyFastItemAtlas {
    @Unique private static Field gooncompose$animatedAtlasFlag;
    @Unique private static boolean gooncompose$flagResolved;

    @Inject(
            method = "prepareItemElements",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/render/GuiRenderer;prepareItemAtlas(Ljava/util/Set;I)Lnet/minecraft/client/gui/render/GuiItemAtlas;",
                    shift = At.Shift.AFTER
            )
    )
    private void gooncompose$skipAnimatedItemAtlas(CallbackInfo ci) {
        if (GuiTargetRedirect.itemRenderSizePx <= 0) return;
        Field flag = gooncompose$animatedAtlasFlag();
        if (flag == null) return;
        try {
            flag.setBoolean(this, false);
        } catch (IllegalAccessException | IllegalArgumentException e) {
            gooncompose$animatedAtlasFlag = null;
        }
    }

    @Unique
    private static Field gooncompose$animatedAtlasFlag() {
        if (gooncompose$flagResolved) return gooncompose$animatedAtlasFlag;
        gooncompose$flagResolved = true;
        try {
            Field flag = GuiRenderer.class.getDeclaredField("immediatelyFast$useAnimatedItemAtlas");
            if (flag.getType() != boolean.class) return null;
            flag.setAccessible(true);
            gooncompose$animatedAtlasFlag = flag;
        } catch (NoSuchFieldException | SecurityException e) {
            gooncompose$animatedAtlasFlag = null;
        }
        return gooncompose$animatedAtlasFlag;
    }
}
//?}
