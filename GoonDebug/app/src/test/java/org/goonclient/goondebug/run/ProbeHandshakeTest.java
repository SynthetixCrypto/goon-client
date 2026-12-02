package org.goonclient.goondebug.run;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.goonclient.goondebug.FakePrism;
import org.goonclient.goondebug.prism.PrismInstallation;
import org.goonclient.goondebug.prism.PrismInstance;
import org.goonclient.goondebug.probe.ProbeMod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProbeHandshakeTest {

    @Test
    @DisplayName("the app writes this run's settings where the probe looks for them")
    void bothHalvesNameTheSameFolder(@TempDir Path temp) throws IOException {
        assertEquals(ProbeMod.DIRECTORY, PrismInstance.PROBE_DIRECTORY,
                "the probe reads its settings from this folder; the app must write them there");

        Path prismDir = temp.resolve("prism");
        Files.createDirectories(prismDir.resolve("instances"));
        Path exe = FakePrism.launcher(prismDir);
        PrismInstallation prism = PrismInstallation.locate(prismDir, exe);
        PrismInstance instance = PrismInstance.createOrUpdate(prism, "GoonDebug", "GoonDebug",
                "26.2", "0.19.3", 4096, 1280, 720, null, List.of());

        assertEquals(instance.gameDir().resolve(ProbeMod.DIRECTORY), instance.probeDir());
    }
}
