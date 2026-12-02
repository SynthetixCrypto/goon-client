package org.goonclient.goondebug.probe;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.List;

final class WorldMaker {

    static final class Refused extends Exception {
        Refused(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private record Rule<T>(GameRule<T> rule, T value) {

        void applyTo(GameRules rules, IntegratedServer server) {
            rules.set(rule, value, server);
        }

        String asCommand() {
            return "gamerule " + rule.id() + " " + value;
        }
    }

    private static final List<Rule<?>> FROZEN_RULES = List.of(
            new Rule<>(GameRules.ADVANCE_TIME, false),
            new Rule<>(GameRules.ADVANCE_WEATHER, false),
            new Rule<>(GameRules.SPAWN_MOBS, false),
            new Rule<>(GameRules.SPAWN_MONSTERS, false),
            new Rule<>(GameRules.MOB_GRIEFING, false),
            new Rule<>(GameRules.RANDOM_TICK_SPEED, 0));

    private static final List<String> EXTRA_FREEZE_COMMANDS = List.of("time set noon", "weather clear");

    static void create(Minecraft client, String worldName, long seed) throws Refused {
        LevelSettings settings = new LevelSettings(worldName, GameType.CREATIVE,
                new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false),
                true, WorldDataConfiguration.DEFAULT);
        WorldOptions options = new WorldOptions(seed, true, false);

        ProbeMod.LOG.info("[goondebug] creating world '{}' (seed {})", worldName, seed);
        try {
            onClientThread(client, () -> client.createWorldOpenFlows().createFreshLevel(
                    worldName, settings, options, WorldPresets::createNormalWorldDimensions, null));
        } catch (RuntimeException e) {
            throw new Refused("Minecraft refused to create the world: " + rootCause(e), e);
        }
    }

    record Frozen(int applied, String how) {
    }

    static Frozen freeze(Minecraft client) {
        IntegratedServer server = client.getSingleplayerServer();
        if (server == null) {
            return new Frozen(freezeViaCommands(client), "commands");
        }
        server.submit(() -> {
            GameRules rules = server.getGameRules();
            for (Rule<?> rule : FROZEN_RULES) {
                rule.applyTo(rules, server);
            }
        }).join();
        return new Frozen(FROZEN_RULES.size(), "game rules");
    }

    private static int freezeViaCommands(Minecraft client) {
        ClientPacketListener connection = client.getConnection();
        if (connection == null) {
            return 0;
        }
        int sent = 0;
        for (Rule<?> rule : FROZEN_RULES) {
            sent += send(client, connection, rule.asCommand());
        }
        for (String command : EXTRA_FREEZE_COMMANDS) {
            sent += send(client, connection, command);
        }
        return sent;
    }

    private static int send(Minecraft client, ClientPacketListener connection, String command) {
        try {
            onClientThread(client, () -> connection.sendCommand(command));
            ProbeMod.sleep(120);
            return 1;
        } catch (RuntimeException e) {
            ProbeMod.LOG.warn("[goondebug] '{}' was refused: {}", command, rootCause(e));
            return 0;
        }
    }

    private static void onClientThread(Minecraft client, Runnable work) {
        client.submit(work).join();
    }

    private static String rootCause(Throwable error) {
        Throwable current = error;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current.toString();
    }
}
