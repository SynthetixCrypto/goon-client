package org.goonclient.goondebug;

import org.goonclient.goondebug.prism.PrismInstallation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FakePrism {

    public static Path launcher(Path prismDir) throws IOException {
        Files.createDirectories(prismDir);
        Path exe = prismDir.resolve(PrismInstallation.binaryName());
        Files.writeString(exe, "");
        exe.toFile().setExecutable(true);
        return exe;
    }
}
