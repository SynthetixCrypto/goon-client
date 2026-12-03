import net.fabricmc.loom.task.RemapJarTask
import org.gradle.kotlin.dsl.register

plugins {
    alias(libs.plugins.kotlin.jvm)
    id("dev.kikugie.loom-back-compat")
    alias(libs.plugins.publishing)
    alias(libs.plugins.ksp)
    alias(libs.plugins.fletchingtable.fabric)
}

class ModData {
    val id = property("mod.id").toString()
    val name = property("mod.name")
    val version = property("mod.version")
    val description = property("mod.description")
    val source = property("mod.source")
    val issues = property("mod.issues")
    val license = property("mod.license").toString()
    val modrinth = property("mod.modrinth")
    val kofi = property("mod.kofi")
    val discord = property("mod.discord")
}

class Dependencies {
    val fabricApiVersion = property("deps.fabric_api_version")
    val oneconfigVersion = property("deps.oneconfig_version")
    val creativecoreStubVersion = property("deps.creativecore_stub_version")
}

class McData {
    val version = stonecutter.current.version
    val dep = property("mod.mc_dep").toString()
}

val mc = McData()
val mod = ModData()
val deps = Dependencies()

val remapped = !stonecutter.eval(mc.version, ">=26.1")
val javaVersion = if (remapped) 21 else 25

version = "${mod.version}+${mc.version}-fabric"

base { archivesName.set(mod.id) }

loom {
//    accessWidenerPath = rootProject.file("src/main/resources/${mod.id}.classtweaker")

    runConfigs.all {
        ideConfigGenerated(stonecutter.current.isActive)
        runDir = "../../run" // This sets the run folder for all mc versions to the same folder. Remove this line if you want individual run folders.
    }

    runConfigs.remove(runConfigs["server"]) // Removes server run configs
}

loom.runs {
    afterEvaluate {
        val mixinJarFile = configurations.runtimeClasspath.get().incoming.artifactView {
            componentFilter {
                it is ModuleComponentIdentifier && it.group == "net.fabricmc" && it.module == "sponge-mixin"
            }
        }.files.first()

        configureEach {
            vmArg("-javaagent:$mixinJarFile")
            vmArg("-XX:+IgnoreUnrecognizedVMOptions")
            vmArg("-XX:+AllowEnhancedClassRedefinition")

            property("mixin.hotSwap", "true")
            property("mixin.debug.export", "true") // Puts mixin outputs in /run/.mixin.out
        }
    }
}


val stub = sourceSets.create("stub") {
    compileClasspath += sourceSets["main"].compileClasspath
}

tasks.named("processResources") { dependsOn("kspStubKotlin") }

val stubJar by tasks.registering(Jar::class) {
    val props = mapOf("creativecore_version" to deps.creativecoreStubVersion)
    props.forEach(inputs::property)

    from(stub.output.classesDirs)
    from(stub.resources)
    filesMatching("fabric.mod.json") { expand(props) }

    archiveFileName = "creativecore-stub.jar"
    destinationDirectory = layout.buildDirectory.dir("devlibs")
}

val nestedStubJar = if (!remapped) stubJar else tasks.register<RemapJarTask>("remapStubJar") {
    inputFile = stubJar.flatMap { it.archiveFile }
    classpath.from(stub.compileClasspath)
    addNestedDependencies = false

    archiveFileName = "creativecore-stub.jar"
    destinationDirectory = layout.buildDirectory.dir("devlibs/remapped")
}

tasks.jar {
    from(nestedStubJar) { into("META-INF/jars") }
}

sourceSets["main"].runtimeClasspath += files(stubJar)

fletchingTable {
    mixins.create("main") {
        mixin("default", "${mod.id}.mixins.json")
    }

    lang.create("main") {
        patterns.add("assets/${mod.id}/lang/**")
    }
}

repositories {
    mavenLocal()
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }

    google()
    mavenCentral()
    maven("https://repo.polyfrost.org/releases")
    maven("https://repo.polyfrost.org/snapshots")
    maven("https://redirector.kotlinlang.org/maven/compose-dev")
    maven("https://jitpack.io") { content { includeGroupAndSubgroups("com.github") } }
    maven("https://nexus.prsm.wtf/repository/maven-public/maven-repo/releases")
    maven("https://central.sonatype.com/repository/maven-snapshots/") { content { includeGroup("net.kyori") } }
    maven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1")
    maven("https://maven.bawnorton.com/releases")
    strictMaven("https://api.modrinth.com/maven", "Modrinth", "maven.modrinth")
    strictMaven("https://www.cursemaven.com", "Curseforge", "curse.maven")
}

dependencies {
    minecraft("com.mojang:minecraft:${mc.version}")
    if (remapped) @Suppress("UnstableApiUsage") mappings(loom.layered { officialMojangMappings() })

    modImplementation(libs.fabricloader)
    modRuntimeOnly(libs.devauth)
    //    include(implementation(libs.mixinconstraints.get())!!)!!
    //    include(implementation(annotationProcessor(libs.mixinsquared.get())!!)!!)

    modImplementation("net.fabricmc.fabric-api:fabric-api:${deps.fabricApiVersion}+${mc.version}")

    modImplementation("org.goonclient.goonconfig:${mc.version}-fabric:${deps.oneconfigVersion}")
    listOf("config", "config-impl", "events", "internal", "ui", "utils", "hud").forEach {
        modImplementation("org.goonclient.goonconfig:$it:${deps.oneconfigVersion}")
    }

    modImplementation(fletchingTable.modrinth("itemphysic-lite", mc.version, "fabric"))
}

// mc_dep fields must be in the format 'x', '>=x', '>=x <=y'
val rangeRegex = Regex(""">=\s*([0-9.]+)(?:\s*<=\s*([0-9.]+))?""")
val exactVersionRegex = Regex("""^\d+\.\d+(\.\d+)?$""")

val modrinthId = findProperty("publish.modrinth")?.toString()?.takeIf { it.isNotBlank() }

// accessTokens should be placed in the user Gradle gradle.properties file
// for example, on Windows this would be "C:\Users\{user}\.gradle\gradle.properties"
// then add:
// modrinth.token=
// curseforge.token=
val publishJar = tasks.named<AbstractArchiveTask>(if ("remapJar" in tasks.names) "remapJar" else "jar")

publishMods {
    file = publishJar.flatMap { it.archiveFile }

    displayName = "${mod.name} ${mod.version}"
    this.version = mod.version.toString()
    changelog = project.rootProject.file("CHANGELOG.md").takeIf { it.exists() }?.readText() ?: "No changelog provided."
    type = STABLE

    modLoaders.add("fabric")

    dryRun = modrinthId == null

    if (modrinthId != null) {
        modrinth {
            projectId = property("publish.modrinth").toString()
            accessToken = findProperty("modrinth.token").toString()

            if (rangeRegex.matches(mc.dep)) {
                val match = rangeRegex.find(mc.dep)!!
                val minVersion = match.groupValues[1]
                val maxVersion = match.groupValues.getOrNull(2)?.takeIf { it.isNotBlank() } ?: "latest"

                minecraftVersionRange {
                    start = minVersion
                    end = maxVersion
                }
            } else if (exactVersionRegex.matches(mc.dep)) {
                minecraftVersions.add(mc.dep)
            }

            requires("fabric-api")
            requires("oneconfig")
            requires("itemphysic-lite")
        }
    }
}

java {
    // withSourcesJar() // Uncomment if you want sources
    toolchain { languageVersion = JavaLanguageVersion.of(javaVersion) }
}

tasks.processResources {
    val props = buildMap {
        put("id", mod.id)
        put("name", mod.name)
        put("version", mod.version)
        put("mcdep", mc.dep)
        put("description", mod.description)
        put("source", mod.source)
        put("issues", mod.issues)
        put("license", mod.license)
        put("modrinth", mod.modrinth)
        put("kofi", mod.kofi)
        put("discord", mod.discord)
        put("fabric_loader_version", libs.versions.fabricloader.get())
        put("java_version", javaVersion.toString())
    }

    props.forEach(inputs::property)

    filesMatching("**/lang/en_us.json") { // Defaults description to English translation
        expand(props)
        filteringCharset = "UTF-8"
    }

    filesMatching("fabric.mod.json") { expand(props) }
    filesMatching("*.mixins.json") { expand(props) }
}

if (stonecutter.current.isActive) {
    rootProject.tasks.register("buildActive") {
        group = "project"
        dependsOn(tasks.named("build"))
    }
}
