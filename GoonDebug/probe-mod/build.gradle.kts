plugins {
    id("fabric-loom") version "1.17.20"
}

dependencies {
    minecraft("com.mojang:minecraft:26.2")
    mappings("net.fabricmc:intermediary:0.0.0:v2")
    modImplementation("net.fabricmc:fabric-loader:0.19.3")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 25
    options.encoding = "UTF-8"
}

tasks.jar {
    manifest {
        attributes(
            "Implementation-Title" to "GoonDebug Probe",
            "Implementation-Version" to project.version,
        )
    }
}

tasks.remapJar {
    archiveBaseName = "goondebug-probe"
    archiveVersion = ""
}
