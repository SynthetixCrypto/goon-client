package org.goonclient.goondebug.run;

public record RunSettings(int warmupSeconds,
                          int measureSeconds,
                          int worldTimeoutSeconds,
                          int renderDistance,
                          int simulationDistance,
                          String worldName,
                          long worldSeed,
                          String serverAddress,
                          String playerName,
                          boolean createWorld) {

    public int launchTimeoutSeconds() {
        return worldTimeoutSeconds + warmupSeconds + measureSeconds + 180;
    }

    public RunSettings forWorldCreation() {
        return new RunSettings(WORLD_CREATION_WARMUP, WORLD_CREATION_MEASURE,
                worldTimeoutSeconds + WORLD_CREATION_EXTRA_TIMEOUT,
                renderDistance, simulationDistance,
                worldName, worldSeed, null, playerName, true);
    }

    private static final int WORLD_CREATION_WARMUP = 45;
    private static final int WORLD_CREATION_MEASURE = 5;
    private static final int WORLD_CREATION_EXTRA_TIMEOUT = 180;
}
