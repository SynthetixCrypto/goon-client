package org.goonclient.betterscreens;

import com.mojang.brigadier.builder.RequiredArgumentBuilder;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import org.goonclient.goonconfig.internal.legacy.command.FabricClientCommandSource;

import org.goonclient.goonconfig.internal.legacy.chat.Component;

import org.goonclient.goonconfig.internal.legacy.command.ClientCommandRegistrationCallback;

import net.fabricmc.api.ModInitializer;

import com.mojang.brigadier.arguments.StringArgumentType;
import org.goonclient.betterscreens.config.BetterScreensConfig;
import org.goonclient.goonconfig.api.notifications.v1.Notifications;

public class BetterScreens
    implements ModInitializer
{
    public static final String ID = "@MOD_ID@";
    public static final String NAME = "@MOD_NAME@";
    public static final String VERSION = "@MOD_VERSION@";

    public static BetterScreensConfig config;

    @Override
    public void onInitialize(
    ) {
        config = new BetterScreensConfig();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> dispatcher.register(
            LiteralArgumentBuilder.<FabricClientCommandSource>literal("invscale")
                .then(RequiredArgumentBuilder.<FabricClientCommandSource, String>argument("scale", StringArgumentType.string())
                    .suggests((s, b) -> {
                        b.suggest("off");
                        b.suggest("none");
                        b.suggest("small");
                        b.suggest("normal");
                        b.suggest("large");
                        b.suggest("auto");
                        b.suggest("0");
                        b.suggest("1");
                        b.suggest("2");
                        b.suggest("3");
                        b.suggest("4");
                        b.suggest("5");
                        return b.buildFuture();
                    })
                    .executes(c -> {
                        String argument = StringArgumentType.getString(c, "scale");
                        if (argument.equalsIgnoreCase("help")) {
                            c.getSource().sendFeedback(Component.literal("             \u00a7eInventory Scale"));
                            c.getSource().sendFeedback(Component.literal("\u00a77Usage: /invscale <scaling>"));
                            c.getSource().sendFeedback(Component.literal("\u00a77Scaling may be a number between 1-5, or"));
                            c.getSource().sendFeedback(Component.literal("\u00a77small/normal/large/auto"));
                            c.getSource().sendFeedback(Component.literal("\u00a77Use '/invscale off' to disable scaling."));
                            return 0;
                        }

                        if (argument.equalsIgnoreCase("off") || argument.equalsIgnoreCase("none")) {
                            Notifications.send("Inventory Scale", "Disabled inventory scaling.");
                            config.inventoryScale = 0;
                            config.save();
                            return 0;
                        }

                        int scaling;
                        if (argument.equalsIgnoreCase("small")) {
                            scaling = 1;
                        } else if (argument.equalsIgnoreCase("normal")) {
                            scaling = 2;
                        } else if (argument.equalsIgnoreCase("large")) {
                            scaling = 3;
                        } else if (argument.equalsIgnoreCase("auto")) {
                            scaling = 5;
                        } else {
                            try {
                                scaling = Integer.parseInt(argument);
                            } catch (Exception e) {
                                Notifications.send("Inventory Scale", "Invalid scaling identifier. Use '/invscale help' for assistance.");
                                return 0;
                            }
                        }

                        if (scaling < 1) {
                            Notifications.send("Inventory Scale", "Disabled inventory scaling.");
                            config.inventoryScale = 0;
                            config.save();
                            return 0;
                        } else if (scaling > 5) {
                            Notifications.send("Inventory Scale", "Invalid scaling. Must be between 1-5.");
                            return 0;
                        }

                        Notifications.send("Inventory Scale", "Set inventory scaling to " + scaling);
                        config.inventoryScale = scaling;
                        config.save();
                        return 1;
                    })
                )
                .executes(c -> {
                    c.getSource().sendFeedback(Component.literal("             \u00a7eInventory Scale"));
                    c.getSource().sendFeedback(Component.literal("\u00a77Usage: /invscale <scaling>"));
                    c.getSource().sendFeedback(Component.literal("\u00a77Scaling may be a number between 1-5, or"));
                    c.getSource().sendFeedback(Component.literal("\u00a77small/normal/large/auto"));
                    c.getSource().sendFeedback(Component.literal("\u00a77Use '/invscale off' to disable scaling."));
                    return 1;
                })
        ));
    }
}
