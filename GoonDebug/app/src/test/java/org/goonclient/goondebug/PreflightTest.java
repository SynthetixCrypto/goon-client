package org.goonclient.goondebug;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.goonclient.goondebug.prism.PrismInstallation;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreflightTest {

    private static Config ready(Path prismDir, Path reportDir) {
        Config config = new Config();
        config.prismDir = prismDir;
        config.prismExe = prismDir.resolve("prismlauncher");
        config.reportDir = reportDir;
        return config;
    }

    private static Preflight.Check find(List<Preflight.Check> checks, String fragment) {
        return checks.stream().filter(check -> check.label().contains(fragment)).findFirst()
                .orElseThrow(() -> new AssertionError("no check mentioning '" + fragment + "'"));
    }

    @Test
    @DisplayName("a Prism directory that is not there blocks, and says how to get one")
    void missingPrismBlocks(@TempDir Path temp) {
        Config config = ready(temp.resolve("nothing-here"), temp.resolve("reports"));
        Preflight.Check check = find(Preflight.inspect(config), "Prism");

        assertTrue(check.blocking());
        assertTrue(check.fix().contains("--prism-dir"), check.fix());
    }

    @Test
    @DisplayName("a folder picked in place of the launcher program blocks before anything runs")
    void aFolderIsNotTheLauncher(@TempDir Path temp) throws Exception {
        Config config = ready(temp, temp.resolve("reports"));
        Files.createDirectories(temp.resolve("instances"));
        config.prismExe = temp;

        Preflight.Check check = find(Preflight.inspect(config), "Prism");
        assertTrue(check.blocking(),
                "a directory is 'executable' on Windows; the run must not get as far as "
                        + "'Cannot run program'");
        assertTrue(check.fix().contains(PrismInstallation.binaryName()), check.fix());
    }

    @Test
    @DisplayName("picking the folder the launcher lives in finds the program inside it")
    void aFolderContainingTheLauncherIsAccepted(@TempDir Path temp) throws Exception {
        Config config = ready(temp, temp.resolve("reports"));
        Files.createDirectories(temp.resolve("instances"));
        Path exe = FakePrism.launcher(temp);
        config.prismExe = temp;

        assertEquals(exe, PrismInstallation.resolveExecutable(temp));
        assertFalse(find(Preflight.inspect(config), "Prism").blocking());
    }

    @Test
    @DisplayName("no world yet is not a problem: the game makes one")
    void aMissingWorldDoesNotBlock(@TempDir Path temp) {
        Config config = ready(temp, temp.resolve("reports"));

        Preflight.Check check = find(Preflight.inspect(config), "Benchmark world");
        assertFalse(check.blocking(),
                "nothing has to be accepted or downloaded to get a world any more");
        assertTrue(check.detail().contains(config.worldName), check.detail());
    }

    @Test
    @DisplayName("a world from an earlier run is recognised rather than remade")
    void anExistingWorldIsFound(@TempDir Path temp) throws Exception {
        Config config = ready(temp, temp.resolve("reports"));
        Path world = temp.resolve("instances").resolve(config.instanceId)
                .resolve("minecraft").resolve("saves").resolve(config.worldName);
        Files.createDirectories(world);
        Files.writeString(world.resolve("level.dat"), "");

        Preflight.Check check = find(Preflight.inspect(config), "Benchmark world");
        assertTrue(check.detail().contains("already there"), check.detail());
    }

    @Test
    @DisplayName("a --copy-world that is not a world blocks, naming what is missing")
    void copyWorldMustBeAWorld(@TempDir Path temp) {
        Config config = ready(temp, temp.resolve("reports"));
        config.copyWorldFrom = temp.resolve("not-a-world");

        Preflight.Check check = find(Preflight.inspect(config), "Minecraft world");
        assertTrue(check.blocking());
        assertTrue(check.detail().contains("level.dat"), check.detail());
    }

    @Test
    @DisplayName("a missing GoonClient is worth saying, but never blocks the run")
    void missingGoonClientOnlyWarns(@TempDir Path temp) {
        Config config = ready(temp, temp.resolve("reports"));
        config.goonClientDir = temp.resolve("elsewhere");

        Preflight.Check check = find(Preflight.inspect(config), "GoonClient");
        assertFalse(check.blocking(), "default settings still find the mod, they just are not yours");
        assertTrue(check.fix().contains("--goonclient-dir"), check.fix());
    }

    @Test
    @DisplayName("requireOk gathers every blocker into one message rather than the first")
    void everyBlockerIsReportedAtOnce(@TempDir Path temp) {
        Config config = ready(temp.resolve("no-prism"), temp.resolve("reports"));
        config.copyWorldFrom = temp.resolve("not-a-world");

        Preflight.NotReady failure = assertThrows(Preflight.NotReady.class,
                () -> Preflight.requireOk(config));
        assertTrue(failure.getMessage().contains("Prism"), failure.getMessage());
        assertTrue(failure.getMessage().contains("Minecraft world"), failure.getMessage());
    }
}
