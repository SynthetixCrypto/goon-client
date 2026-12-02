package org.goonclient.betterscreens.mixins;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.ChatScreen;
import net.minecraft.client.gui.screen.menu.options.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.menu.options.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.menu.options.OptionsScreen;
import net.minecraft.client.gui.screen.menu.options.SoundsScreen;
import net.minecraft.client.gui.screen.menu.options.VideoOptionsScreen;
import net.minecraft.client.gui.screen.menu.resourcepacks.ResourcePacksScreen;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import org.goonclient.betterscreens.BetterScreens;
import org.goonclient.betterscreens.config.BetterScreensConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Shadow
    private Minecraft minecraft;

    @Unique
    private static final Set<Class<?>> betterscreens$preventServerFromClosing = new HashSet<>(Arrays.asList(
        //PauseScreen.class,
        OptionsScreen.class,
        ResourcePacksScreen.class,
        SoundsScreen.class,
        VideoOptionsScreen.class,
        ControlsOptionsScreen.class,
        LanguageOptionsScreen.class,
        //AccessibilityOptionsScreen.class,
        ChatScreen.class
    ));

    @WrapWithCondition(method = "handleCloseInventoryMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/living/player/LocalClientPlayerEntity;doCloseMenu()V"))
    public boolean betterscreens$handleContainerClose(LocalClientPlayerEntity instance) {
        if (BetterScreens.config.preventClosingScreens) {
            Screen screen = this.minecraft.screen;
            return screen == null || !betterscreens$preventServerFromClosing.contains(screen.getClass());
        }

        return true;
    }

}
