package org.goonclient.compose.minecraft.mixin.render;

//? if >= 1.21.11 {
import net.minecraft.client.gui.navigation.ScreenRectangle;
//? if >= 26.1 {
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.ScreenArea;
//?} else {
/*import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.ScreenArea;
*///?}
import org.jspecify.annotations.Nullable;
import org.goonclient.compose.minecraft.render.blaze.BlazeRenderer;
import org.goonclient.compose.minecraft.render.blaze.StackingGuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GuiRenderState.class)
public abstract class Mixin_GuiRenderStateStacking implements StackingGuiRenderState {
    @Shadow private @Nullable ScreenRectangle lastElementBounds;

    @Shadow public abstract void up();

    @Unique private int gooncompose$stacked = -1;
    @Unique private int gooncompose$left;
    @Unique private int gooncompose$top;
    @Unique private int gooncompose$right;
    @Unique private int gooncompose$bottom;
    @Unique private boolean gooncompose$barrier;

    @Override
    public void gooncompose$setStacking(boolean stacking) {
        gooncompose$stacked = stacking ? 0 : -1;
    }

    @Inject(method = "findAppropriateNode", at = @At("HEAD"), cancellable = true)
    private void gooncompose$stack(ScreenArea area, CallbackInfoReturnable<Boolean> cir) {
        if (gooncompose$stacked < 0) return;
        ScreenRectangle bounds = area.bounds();
        if (bounds == null) return;
        boolean barrier = area instanceof BlazeRenderer.Mesh mesh && mesh.getGlass();
        if (gooncompose$stacked++ == 0) {
            gooncompose$reset(bounds, barrier);
            return;
        }
        if (barrier || gooncompose$barrier || gooncompose$overlaps(bounds)) {
            up();
            gooncompose$reset(bounds, barrier);
        } else {
            gooncompose$left = Math.min(gooncompose$left, bounds.left());
            gooncompose$top = Math.min(gooncompose$top, bounds.top());
            gooncompose$right = Math.max(gooncompose$right, bounds.right());
            gooncompose$bottom = Math.max(gooncompose$bottom, bounds.bottom());
        }
        lastElementBounds = bounds;
        cir.setReturnValue(true);
    }

    @Unique
    private boolean gooncompose$overlaps(ScreenRectangle b) {
        return gooncompose$left < b.right() && b.left() < gooncompose$right && gooncompose$top < b.bottom() && b.top() < gooncompose$bottom;
    }

    @Unique
    private void gooncompose$reset(ScreenRectangle b, boolean barrier) {
        gooncompose$left = b.left();
        gooncompose$top = b.top();
        gooncompose$right = b.right();
        gooncompose$bottom = b.bottom();
        gooncompose$barrier = barrier;
    }
}
//?}
