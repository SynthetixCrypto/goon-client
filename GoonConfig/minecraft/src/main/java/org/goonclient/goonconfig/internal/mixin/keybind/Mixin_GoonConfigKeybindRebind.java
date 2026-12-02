package org.goonclient.goonconfig.internal.mixin.keybind;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.LinkedHashSet;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import org.goonclient.goonconfig.api.ui.v1.keybind.internal.MinecraftKeybindBridgeImpl;
import org.goonclient.goonconfig.internal.ui.keybind.GoonConfigKeybindRecorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >= 1.21.10 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
//?}

//? if >= 1.21.10 && < 26.3 {
/*import net.minecraft.client.Minecraft;
*///?}

//? if = 1.8.9 {
/*import org.lwjgl.input.Mouse;
import org.goonclient.goonconfig.internal.legacy.KeyCodes;
*///?}

//? if sdl {
import org.lwjgl.sdl.SDLMouse;
//?} else {
/*import org.lwjgl.glfw.GLFW;
import org.goonclient.goonconfig.api.platform.v1.Platform;
*///?}

@Mixin(KeyBindsScreen.class)
public class Mixin_GoonConfigKeybindRebind implements GoonConfigKeybindRecorder {
    @Shadow public KeyMapping selectedKey;
    //? if > 1.8.9
    @Shadow private KeyBindsList keyBindsList;

    @Unique private final LinkedHashSet<Integer> goonconfig$keys = new LinkedHashSet<>();
    @Unique private final LinkedHashSet<Integer> goonconfig$mouse = new LinkedHashSet<>();
    @Unique private boolean goonconfig$recording = false;
    @Unique private KeyMapping goonconfig$target = null;

    //? if >=1.21.10 {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void goonconfig$keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!goonconfig$isOurs()) return;
        if (event.key() == InputConstants.KEY_ESCAPE) {
            goonconfig$recordEscape();
            cir.setReturnValue(true);
            return;
        }
        goonconfig$recordKey(event.key());
        cir.setReturnValue(true);
    }
    //?} else {
    /*@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    //? if > 1.8.9 {
    private void goonconfig$keyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
    //?} else
    //private void goonconfig$keyPressed(char keyChar, int keyCode, CallbackInfo ci) {
        if (!goonconfig$isOurs()) return;
        //? if = 1.8.9 {
        /^keyCode = KeyCodes.fromLegacy(keyCode).getValue();
        if (keyCode <= 0) {
            ci.cancel();
            return;
        }
        ^///?}
        if (keyCode == InputConstants.KEY_ESCAPE) {
            goonconfig$recordEscape();
            //$ if > 1.8.9 'cir.setReturnValue(true);' else 'ci.cancel();'
            cir.setReturnValue(true);
            return;
        }
        goonconfig$recordKey(keyCode);
        //$ if > 1.8.9 'cir.setReturnValue(true);' else 'ci.cancel();'
        cir.setReturnValue(true);
    }
    *///?}

    //? if >=1.21.10 {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void goonconfig$mouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (!goonconfig$isOurs()) return;
        goonconfig$recordMouse(event.button());
        cir.setReturnValue(true);
    }
    //?} else {
    /*@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    //? if > 1.8.9 {
    private void goonconfig$mouseClicked(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
    //?} else
    //private void goonconfig$mouseClicked(int mouseX, int mouseY, int button, CallbackInfo ci) {
        if (!goonconfig$isOurs()) return;
        //? if = 1.8.9
        //button = KeyCodes.mouseFromLegacy(button);
        goonconfig$recordMouse(button);
        //$ if > 1.8.9 'cir.setReturnValue(true);' else 'ci.cancel();'
        cir.setReturnValue(true);
    }
    *///?}

    //? if >=26.1 {
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void goonconfig$poll(CallbackInfo ci) {
        goonconfig$pollInputs();
    }
    //?} else {
    /*@Inject(method = "render", at = @At("HEAD"))
    //? if > 1.8.9 {
    private void goonconfig$poll(CallbackInfo ci) {
    //?} else
    //private void goonconfig$poll(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
        goonconfig$pollInputs();
    }
    *///?}

    @Unique
    private void goonconfig$pollInputs() {
        MinecraftKeybindBridgeImpl bridge = MinecraftKeybindBridgeImpl.instance();
        if (bridge != null) bridge.setActiveRebind(goonconfig$target != null ? goonconfig$target : this.selectedKey);
        if (!goonconfig$recording) return;
        for (int k : goonconfig$keys) {
            //? if sdl {
            if (InputConstants.isKeyDown(k)) return;
            //?} else {
            /*//~ if < 1.21.10 'Minecraft.getInstance().getWindow()' -> 'Platform.compatibility().windowHandle()'
            if (InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), k)) return;
            *///?}
        }
        //? if sdl {
        int buttons = SDLMouse.SDL_GetMouseState(null, null);
        for (int b : goonconfig$mouse) {
            if (b > 0 && b <= Integer.SIZE && (buttons & (1 << (b - 1))) != 0) return;
        }
        //?} elif > 1.8.9 {
        /*long window = Platform.compatibility().windowHandle();
        for (int b : goonconfig$mouse) if (GLFW.glfwGetMouseButton(window, b) != InputConstants.RELEASE) return;
        *///?} else
        //for (int b : goonconfig$mouse) if (Mouse.isButtonDown(KeyCodes.mouseToLegacy(b))) return;
        goonconfig$commit();
    }

    @Override
    public boolean goonconfig$isOurs() {
        if (goonconfig$target != null) return true;
        KeyMapping sel = this.selectedKey;
        if (sel == null) return false;
        MinecraftKeybindBridgeImpl bridge = MinecraftKeybindBridgeImpl.instance();
        return bridge != null && bridge.bindFor(sel) != null;
    }

    @Unique
    private boolean goonconfig$begin() {
        if (goonconfig$target == null) {
            KeyMapping sel = this.selectedKey;
            MinecraftKeybindBridgeImpl bridge = MinecraftKeybindBridgeImpl.instance();
            if (sel == null || bridge == null || bridge.bindFor(sel) == null) return false;
            goonconfig$target = sel;
        }
        goonconfig$recording = true;
        return true;
    }

    @Override
    public void goonconfig$recordKey(int keyCode) {
        //? if sdl
        if (keyCode <= 0) return;
        if (!goonconfig$begin()) return;
        goonconfig$keys.add(keyCode);
        goonconfig$preview();
    }

    @Unique
    private void goonconfig$recordMouse(int button) {
        if (!goonconfig$begin()) return;
        goonconfig$mouse.add(button);
        goonconfig$preview();
    }

    @Override
    public void goonconfig$recordEscape() {
        MinecraftKeybindBridgeImpl bridge = MinecraftKeybindBridgeImpl.instance();
        KeyMapping target = goonconfig$target != null ? goonconfig$target : this.selectedKey;
        if (bridge != null && target != null) {
            bridge.clearPreview();
            bridge.menuUnbind(target);
        }
        goonconfig$reset();
        goonconfig$finishSelection();
    }

    @Unique
    private void goonconfig$preview() {
        MinecraftKeybindBridgeImpl bridge = MinecraftKeybindBridgeImpl.instance();
        if (bridge == null || goonconfig$target == null) return;
        bridge.setPreview(goonconfig$target, goonconfig$toArray(goonconfig$keys), goonconfig$toArray(goonconfig$mouse));
        //? if > 1.8.9
        if (this.keyBindsList != null) this.keyBindsList.resetMappingAndUpdateButtons();
    }

    @Unique
    private void goonconfig$commit() {
        KeyMapping sel = goonconfig$target;
        MinecraftKeybindBridgeImpl bridge = MinecraftKeybindBridgeImpl.instance();
        if (sel != null && bridge != null && (!goonconfig$keys.isEmpty() || !goonconfig$mouse.isEmpty())) {
            bridge.menuRebind(sel, goonconfig$toArray(goonconfig$keys), goonconfig$toArray(goonconfig$mouse), true);
        }
        if (bridge != null) bridge.clearPreview();
        goonconfig$reset();
        goonconfig$finishSelection();
    }

    @Unique
    private void goonconfig$finishSelection() {
        this.selectedKey = null;
        //? if > 1.8.9
        if (this.keyBindsList != null) this.keyBindsList.resetMappingAndUpdateButtons();
    }

    @Unique
    private void goonconfig$reset() {
        goonconfig$recording = false;
        goonconfig$keys.clear();
        goonconfig$mouse.clear();
        goonconfig$target = null;
    }

    @Unique
    private static int[] goonconfig$toArray(LinkedHashSet<Integer> set) {
        if (set.isEmpty()) return null;
        int[] out = new int[set.size()];
        int i = 0;
        for (int v : set) out[i++] = v;
        return out;
    }
}
