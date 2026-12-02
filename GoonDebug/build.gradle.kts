plugins {
    id("java")
}

allprojects {
    group = "org.goonclient"
    version = "1.0.2"

    repositories {
        mavenCentral()
        maven("https://maven.fabricmc.net/")
    }
}
