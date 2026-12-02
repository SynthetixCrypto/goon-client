package org.goonclient.goonplus.mixin.client;

//? if > 1.8.9 {
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.goonclient.goonplus.client.launcher.SessionRefresh;
import org.goonclient.goonplus.client.launcher.SessionRefreshPrompt;
import org.goonclient.goonplus.client.network.p2p.P2PSessionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class MixinDisconnectedScreen extends Screen {
    private MixinDisconnectedScreen(Component title) {
        super(title);
    }

    @Shadow
    @Final
    private LinearLayout layout;

    @Unique
    private boolean goonplus$promptResolved;

    @Unique
    private SessionRefreshPrompt goonplus$prompt;

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;allowsMultiplayer()Z"))
    private void goonplus$addRefreshSessionButton(CallbackInfo ci) {
        if (!this.goonplus$promptResolved) {
            this.goonplus$promptResolved = true;
            this.goonplus$prompt = SessionRefresh.createPrompt();
        }
        SessionRefreshPrompt prompt = this.goonplus$prompt;
        if (prompt == null) {
            return;
        }
        Button button = Button.builder(prompt.label(), pressed -> prompt.onPress()).width(200).build();
        this.layout.addChild(button);
        prompt.attach(button, this);
    }

    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;allowsMultiplayer()Z"))
    private void goonplus$addRejoinButton(CallbackInfo ci) {
        if (!P2PSessionManager.canRejoin()) {
            return;
        }
        this.layout.addChild(Button.builder(Component.literal("Rejoin world"), pressed -> {
            P2PSessionManager.rejoin();
        }).width(200).build());
    }
}
//?} else {
/*import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.goonclient.goonplus.client.launcher.SessionRefresh;
import org.goonclient.goonplus.client.launcher.SessionRefreshPrompt;
import org.goonclient.goonplus.client.network.p2p.P2PSessionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public abstract class MixinDisconnectedScreen extends Screen {
    @Unique
    private static final int GOONPLUS_REFRESH_BUTTON_ID = 0x504C5553;

    @Unique
    private static final int GOONPLUS_REJOIN_BUTTON_ID = 0x504C5554;

    @Shadow
    private int textHeight;

    @Unique
    private boolean goonplus$promptResolved;

    @Unique
    private SessionRefreshPrompt goonplus$prompt;

    @Inject(method = "init", at = @At("TAIL"))
    private void goonplus$addRefreshSessionButton(CallbackInfo ci) {
        if (!this.goonplus$promptResolved) {
            this.goonplus$promptResolved = true;
            this.goonplus$prompt = SessionRefresh.createPrompt();
        }
        SessionRefreshPrompt prompt = this.goonplus$prompt;
        if (prompt == null) {
            return;
        }
        int y = this.height / 2 + this.textHeight / 2 + this.textRenderer.fontHeight + 24;
        ButtonWidget button = new ButtonWidget(GOONPLUS_REFRESH_BUTTON_ID, this.width / 2 - 100, y, prompt.label().getString());
        this.buttons.add(button);
        prompt.attach(button, this);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void goonplus$addRejoinButton(CallbackInfo ci) {
        if (!P2PSessionManager.canRejoin()) {
            return;
        }
        int rows = this.goonplus$prompt == null ? 1 : 2;
        int y = this.height / 2 + this.textHeight / 2 + this.textRenderer.fontHeight + 24 * rows;
        this.buttons.add(new ButtonWidget(GOONPLUS_REJOIN_BUTTON_ID, this.width / 2 - 100, y, "Rejoin world"));
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void goonplus$pressRejoinButton(ButtonWidget button, CallbackInfo ci) {
        if (button.id == GOONPLUS_REJOIN_BUTTON_ID) {
            P2PSessionManager.rejoin();
            ci.cancel();
        }
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void goonplus$pressRefreshSessionButton(ButtonWidget button, CallbackInfo ci) {
        if (button.id == GOONPLUS_REFRESH_BUTTON_ID && this.goonplus$prompt != null) {
            this.goonplus$prompt.onPress();
            ci.cancel();
        }
    }
}
*///?}
