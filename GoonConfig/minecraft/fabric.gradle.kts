plugins {
    id("net.fabricmc.fabric-loom")
    id("goonconfig-bridge") // creates the modImplementation and friends configurations
    id("goonconfig-fabric")
}

dependencies {
    if (versionedCatalog.has("modmenu"))
    implementation(versionedCatalog["modmenu"])
}