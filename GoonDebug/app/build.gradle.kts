plugins {
    id("java")
    id("application")
}

dependencies {
    testImplementation(project(path = ":probe-mod", configuration = "namedElements"))
    testImplementation("net.fabricmc:fabric-loader:0.19.3")
    testImplementation("org.slf4j:slf4j-api:2.0.16")
    testRuntimeOnly("org.slf4j:slf4j-simple:2.0.16")
    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
    options.encoding = "UTF-8"
}

sourceSets {
    create("bootstrap")
}

tasks.named<JavaCompile>("compileBootstrapJava") {
    options.release = 8
    options.encoding = "UTF-8"
    options.compilerArgs.add("-Xlint:-options")
}

application {
    mainClass = "org.goonclient.goondebug.Boot"
}

tasks.processResources {
    dependsOn(":probe-mod:remapJar")
    from(project(":probe-mod").tasks.named("remapJar")) {
        into("org/goonclient/goondebug/embedded")
        rename { "goondebug-probe.jar" }
    }
}

tasks.jar {
    archiveBaseName = "GoonDebug"
    archiveClassifier = ""
    archiveVersion = ""
    from(sourceSets["bootstrap"].output)
    manifest {
        attributes(
            "Main-Class" to "org.goonclient.goondebug.Boot",
            "Implementation-Title" to "GoonDebug",
            "Implementation-Version" to project.version,
            "Enable-Native-Access" to "ALL-UNNAMED",
        )
    }
}

tasks.test {
    useJUnitPlatform()
    testLogging { events("passed", "failed", "skipped") }
    systemProperty("java.awt.headless", "true")
}
