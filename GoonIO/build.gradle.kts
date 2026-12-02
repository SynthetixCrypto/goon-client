plugins {
    `java-library`
    `maven-publish`
}

group = property("project.group") as String
version = property("project.version") as String

java {
    withSourcesJar()
}

// Fills @PROJECT_NAME@ / @PROJECT_VERSION@ in GoonIO.java (previously done by the deftu toolkit's bloom plugin).
val bloomSources by tasks.registering(Sync::class) {
    from("src/main/java")
    into(layout.buildDirectory.dir("bloom/main/java"))
    val tokens = mapOf("PROJECT_NAME" to rootProject.name, "PROJECT_VERSION" to version.toString())
    inputs.properties(tokens)
    filter<org.apache.tools.ant.filters.ReplaceTokens>("tokens" to tokens)
}
tasks.withType<JavaCompile>().configureEach { options.release.set(8) }
sourceSets.main { java.setSrcDirs(listOf(bloomSources)) }

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.jetbrains:annotations:24.0.1")

    @Suppress("GradlePackageUpdate")
    implementation("org.apache.logging.log4j:log4j-api:2.0-beta9")
    @Suppress("GradlePackageUpdate")
    testRuntimeOnly(runtimeOnly("org.apache.logging.log4j:log4j-core:2.0-beta9")!!)

    testImplementation("org.junit.jupiter:junit-jupiter-api:5.9.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.9.2")
}

publishing {
    publications.create<MavenPublication>("maven") { from(components["java"]) }
    repositories {
        fun MavenArtifactRepository.setupGoonClientRepo() {
            credentials(PasswordCredentials::class.java)

            authentication {
                create<BasicAuthentication>("basic")
            }
        }

        maven {
            name = "goonclientReleases"
            url = uri("https://repo.polyfrost.org/releases")
            setupGoonClientRepo()

        }

        maven {
            name = "goonclientSnapshots"
            url = uri("https://repo.polyfrost.org/snapshots")
            setupGoonClientRepo()
        }
    }
}

tasks {
    test {
        useJUnitPlatform()
    }
}
