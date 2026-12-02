package org.goonclient.goondebug.bench;

import org.goonclient.goondebug.prism.PrismInstance;
import org.goonclient.goondebug.run.GameRunner;
import org.goonclient.goondebug.run.RunSettings;
import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

public final class BenchmarkWorld {

    public static boolean exists(PrismInstance instance, String worldName) {
        return Files.isRegularFile(instance.savesDir().resolve(worldName).resolve("level.dat"));
    }

    public static void ensure(PrismInstance instance, GameRunner runner, RunSettings settings)
            throws IOException {
        String worldName = settings.worldName();
        if (exists(instance, worldName)) {
            Log.info("benchmark world '" + worldName + "' is already there");
            return;
        }

        Log.section("Making the benchmark world");
        Log.info("starting the game once to create '" + worldName + "' from seed "
                + settings.worldSeed() + "; this takes a few minutes and happens only once");

        GameRunner.Attempt attempt = runner.run("worldgen", settings.forWorldCreation());
        if (!exists(instance, worldName)) {
            throw new IOException("""
                    The game did not produce a benchmark world.

                    %s

                    The launch log is in %s. You can also make a world yourself in the
                    instance and point the debugger at it with --world <name>, or bring one
                    of your own with --copy-world <path>."""
                    .formatted(attempt.failure() == null
                                    ? "It started and exited without creating one."
                                    : attempt.failure(),
                            instance.probeDir()));
        }
        Log.info("benchmark world ready at " + instance.savesDir().resolve(worldName));
    }

    public static void copyExisting(PrismInstance instance, Path source, String worldName)
            throws IOException {
        if (!Files.isRegularFile(source.resolve("level.dat"))) {
            throw new IOException("not a Minecraft world (no level.dat): " + source);
        }
        Path target = instance.savesDir().resolve(worldName);
        Files.createDirectories(instance.savesDir());
        if (Files.exists(target)) {
            Log.info("benchmark world '" + worldName + "' already present; leaving it alone");
            return;
        }
        Log.info("copying " + source + " into the benchmark instance");
        copyTree(source, target);
    }

    private static void copyTree(Path source, Path target) throws IOException {
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path path : paths.toList()) {
                Path destination = target.resolve(source.relativize(path).toString());
                if (Files.isDirectory(path)) {
                    Files.createDirectories(destination);
                } else {
                    Files.createDirectories(destination.getParent());
                    Files.copy(path, destination, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
