package org.goonclient.fpslimiter;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import org.goonclient.goonconfig.internal.legacy.command.FabricClientCommandSource;

import org.goonclient.goonconfig.internal.legacy.command.ClientCommandRegistrationCallback;

import net.fabricmc.api.ModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.system.SoundEngine;
import org.lwjgl.opengl.Display;
import org.goonclient.fpslimiter.config.FPSLimiterConfig;
import org.goonclient.fpslimiter.mixin.SoundHandlerAccessor;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import org.goonclient.goonconfig.api.event.v1.EventManager;
import org.goonclient.goonconfig.api.event.v1.events.TickEvent;
import org.goonclient.goonconfig.api.event.v1.invoke.impl.Subscribe;
import org.goonclient.goonconfig.api.notifications.v1.Notifications;

public class FPSLimiter
        implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static FPSLimiterConfig config;


    private boolean previousActive = true;
    private float previousVolume = -1f;

    @Subscribe
    public void onTick(TickEvent.Start event) {
        boolean active = Display.isActive();
        if (active != previousActive) {
            previousActive = active;
            handleFocusChange();
        }
    }

    private void handleFocusChange() {
        if (previousActive) {
            if (previousVolume == -1f) return;
            ((SoundHandlerAccessor) Minecraft.getInstance().getSoundManager()).getSoundManager().setVolume(SoundCategory.MASTER, previousVolume);
            previousVolume = -1f;
        } else {
            SoundEngine soundManager = ((SoundHandlerAccessor) Minecraft.getInstance().getSoundManager()).getSoundManager();
            previousVolume = Minecraft.getInstance().options.getSoundCategoryVolume(SoundCategory.MASTER);
            if (previousVolume == -1f) return;
            soundManager.setVolume(SoundCategory.MASTER, config.unfocusedSounds * previousVolume);
        }
    }

    @Override
    public void onInitialize(
    ) {
        config = new FPSLimiterConfig();
        EventManager.INSTANCE.register(this);

        ((MinecraftHook) Minecraft.getInstance()).fpsLimiter$loaded();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> dispatcher.register(
                LiteralArgumentBuilder.<FabricClientCommandSource>literal("fps")
                        .then(RequiredArgumentBuilder.<FabricClientCommandSource, Integer>argument("amount", IntegerArgumentType.integer())
                                .executes(c -> {
                                    int amount = IntegerArgumentType.getInteger(c, "amount");
                                    if (amount < 0) {
                                        Notifications.send("Custom FPS Limiter", "You cannot set your framerate to a negative number.");
                                        return 0;
                                    } else if (amount == config.customFpsLimit) {
                                        Notifications.send("Custom FPS Limiter", "Custom framerate is already set to this value.");
                                        return 0;
                                    }
                                    config.customFpsLimit = amount;
                                    config.save();
                                    String message = amount == 0 ? "Custom framerate was reset." : "Custom framerate set to " + amount + ".";
                                    Notifications.send("Custom FPS Limiter", message);
                                    return 0;
                                })
                        )
        ));
    }

}