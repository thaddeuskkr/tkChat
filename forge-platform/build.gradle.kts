import org.gradle.api.attributes.java.TargetJvmVersion

plugins {
    java
    id("com.modrinth.minotaur")
    id("net.minecraftforge.gradle")
    id("net.minecraftforge.renamer")
}

data class ForgeTarget(
    val compileMinecraftVersion: String,
    val compileForgeVersion: String,
    val versionLabel: String,
    val minecraftVersionRange: String,
    val forgeVersionRange: String,
    val supportedMinecraftVersions: List<String>,
    val javaVersion: Int,
    val dependencyJavaVersion: Int = javaVersion,
    val eventSources: String,
    val minecraftSources: String,
    val mixinSources: String = "forge-platform/src/official_mixin/java",
    val legacyRuntimeMappings: Boolean = false
)

val targets = mapOf(
    "forge-1.20" to ForgeTarget(
        compileMinecraftVersion = "1.20",
        compileForgeVersion = "46.0.14",
        versionLabel = "1.20",
        minecraftVersionRange = "[1.20,1.20.1)",
        forgeVersionRange = "[46,47)",
        supportedMinecraftVersions = listOf("1.20"),
        javaVersion = 17,
        eventSources = "forge-platform/src/network_events/java",
        minecraftSources = "forge-platform/src/network_payload/java",
        mixinSources = "forge-platform/src/srg_mixin/java",
        legacyRuntimeMappings = true
    ),
    "forge-1.20.1" to ForgeTarget(
        compileMinecraftVersion = "1.20.1",
        compileForgeVersion = "47.0.0",
        versionLabel = "1.20.1",
        minecraftVersionRange = "[1.20.1,1.20.2)",
        forgeVersionRange = "[47,48)",
        supportedMinecraftVersions = listOf("1.20.1"),
        javaVersion = 17,
        eventSources = "forge-platform/src/network_events/java",
        minecraftSources = "forge-platform/src/network_payload/java",
        mixinSources = "forge-platform/src/srg_mixin/java",
        legacyRuntimeMappings = true
    ),
    "forge-1.20.2" to ForgeTarget(
        compileMinecraftVersion = "1.20.2",
        compileForgeVersion = "48.0.0",
        versionLabel = "1.20.2",
        minecraftVersionRange = "[1.20.2,1.20.3)",
        forgeVersionRange = "[48,49)",
        supportedMinecraftVersions = listOf("1.20.2"),
        javaVersion = 17,
        eventSources = "forge-platform/src/legacy_events/java",
        minecraftSources = "forge-platform/src/discarded_payload/java",
        mixinSources = "forge-platform/src/srg_mixin/java",
        legacyRuntimeMappings = true
    ),
    "forge-1.20.3" to ForgeTarget(
        compileMinecraftVersion = "1.20.3",
        compileForgeVersion = "49.0.1",
        versionLabel = "1.20.3",
        minecraftVersionRange = "[1.20.3,1.20.4)",
        forgeVersionRange = "[49.0.1,49.0.3)",
        supportedMinecraftVersions = listOf("1.20.3"),
        javaVersion = 17,
        eventSources = "forge-platform/src/legacy_events/java",
        minecraftSources = "forge-platform/src/discarded_payload/java",
        mixinSources = "forge-platform/src/srg_mixin/java",
        legacyRuntimeMappings = true
    ),
    "forge-1.20.4" to ForgeTarget(
        compileMinecraftVersion = "1.20.4",
        compileForgeVersion = "49.0.3",
        versionLabel = "1.20.4",
        minecraftVersionRange = "[1.20.4,1.20.5)",
        forgeVersionRange = "[49.0.3,50)",
        supportedMinecraftVersions = listOf("1.20.4"),
        javaVersion = 17,
        eventSources = "forge-platform/src/legacy_events/java",
        minecraftSources = "forge-platform/src/discarded_payload/java",
        mixinSources = "forge-platform/src/srg_mixin/java",
        legacyRuntimeMappings = true
    ),
    "forge-1.20.6" to ForgeTarget(
        compileMinecraftVersion = "1.20.6",
        compileForgeVersion = "50.0.0",
        versionLabel = "1.20.6",
        minecraftVersionRange = "[1.20.6,1.20.7)",
        forgeVersionRange = "[50,51)",
        supportedMinecraftVersions = listOf("1.20.6"),
        javaVersion = 21,
        eventSources = "forge-platform/src/legacy_events/java",
        minecraftSources = "forge-platform/src/discarded_payload/java"
    ),
    "forge-1.21-legacy" to ForgeTarget(
        compileMinecraftVersion = "1.21",
        compileForgeVersion = "51.0.33",
        versionLabel = "1.21-1.21.5",
        minecraftVersionRange = "[1.21,1.21.6)",
        forgeVersionRange = "[51,56)",
        supportedMinecraftVersions = listOf("1.21", "1.21.1", "1.21.3", "1.21.4", "1.21.5"),
        javaVersion = 21,
        eventSources = "forge-platform/src/legacy_events/java",
        minecraftSources = "forge-platform/src/resource_location/java"
    ),
    "forge-1.21-modern" to ForgeTarget(
        compileMinecraftVersion = "1.21.6",
        compileForgeVersion = "56.0.9",
        versionLabel = "1.21.6-1.21.10",
        minecraftVersionRange = "[1.21.6,1.21.11)",
        forgeVersionRange = "[56,61)",
        supportedMinecraftVersions = listOf("1.21.6", "1.21.7", "1.21.8", "1.21.9", "1.21.10"),
        javaVersion = 21,
        eventSources = "forge-platform/src/modern_events/java",
        minecraftSources = "forge-platform/src/resource_location/java"
    ),
    "forge-1.21.11" to ForgeTarget(
        // Forge 61.0.0 userdev has an upstream source-remapping collision. Forge 62
        // exposes the same APIs used by this bridge and provides a buildable named surface.
        compileMinecraftVersion = "26.1",
        compileForgeVersion = "62.0.0",
        versionLabel = "1.21.11",
        minecraftVersionRange = "[1.21.11,1.21.12)",
        forgeVersionRange = "[61,62)",
        supportedMinecraftVersions = listOf("1.21.11"),
        javaVersion = 21,
        dependencyJavaVersion = 25,
        eventSources = "forge-platform/src/modern_events/java",
        minecraftSources = "forge-platform/src/identifier/java"
    ),
    "forge-26.1" to ForgeTarget(
        compileMinecraftVersion = "26.1",
        compileForgeVersion = "62.0.0",
        versionLabel = "26.1.x",
        minecraftVersionRange = "[26.1,26.2)",
        forgeVersionRange = "[62,65)",
        supportedMinecraftVersions = listOf("26.1", "26.1.1", "26.1.2"),
        javaVersion = 25,
        eventSources = "forge-platform/src/modern_events/java",
        minecraftSources = "forge-platform/src/identifier/java"
    ),
    "forge-26.2" to ForgeTarget(
        compileMinecraftVersion = "26.2",
        compileForgeVersion = "65.0.0",
        versionLabel = "26.2",
        minecraftVersionRange = "[26.2,26.3)",
        forgeVersionRange = "[65,66)",
        supportedMinecraftVersions = listOf("26.2"),
        javaVersion = 25,
        eventSources = "forge-platform/src/modern_events/java",
        minecraftSources = "forge-platform/src/identifier/java"
    ),
    "forge-26.3" to ForgeTarget(
        compileMinecraftVersion = "26.3",
        compileForgeVersion = "66.0.0",
        versionLabel = "26.3",
        minecraftVersionRange = "[26.3,26.4)",
        forgeVersionRange = "[66,67)",
        supportedMinecraftVersions = listOf("26.3"),
        javaVersion = 25,
        eventSources = "forge-platform/src/modern_events/java",
        minecraftSources = "forge-platform/src/identifier/java"
    )
)

val target = requireNotNull(targets[project.name]) {
    "No Forge target is configured for ${project.name}"
}
val artifactVersion = project.version.toString()

base.archivesName.set("tkChat-Forge-${target.versionLabel}")

sourceSets {
    main {
        java.setSrcDirs(listOf(
            rootProject.file("forge-platform/src/main/java"),
            rootProject.file(target.eventSources),
            rootProject.file(target.minecraftSources),
            rootProject.file(target.mixinSources)
        ))
        resources.setSrcDirs(listOf(rootProject.file("forge-platform/src/main/resources")))
    }
    test {
        java.setSrcDirs(listOf(rootProject.file("forge-platform/src/test/java")))
    }
}

minecraft {
    runs {
        register("server") {
            workingDir.convention(rootProject.layout.projectDirectory.dir("run/${project.name}"))
            args("--nogui")
            systemProperty("eventbus.api.strictRuntimeChecks", "true")
            mods {
                register("tkchat") {
                    source(sourceSets.main.get())
                }
            }
        }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

val forgeDependency = minecraft.dependency(
    "net.minecraftforge:forge:${target.compileMinecraftVersion}-${target.compileForgeVersion}")

dependencies {
    implementation(forgeDependency)

    testImplementation(platform("org.junit:junit-bom:6.0.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

configurations.configureEach {
    if (target.compileForgeVersion.substringBefore('.').toInt() <= 51) {
        // Forge 46-51 require the jopt.simple module name from 5.x.
        // A newer transitive launcher otherwise upgrades it to 6.x (module joptsimple).
        resolutionStrategy.force("net.sf.jopt-simple:jopt-simple:5.0.4")
    }
    if (isCanBeResolved) {
        attributes.attribute(
            TargetJvmVersion.TARGET_JVM_VERSION_ATTRIBUTE,
            target.dependencyJavaVersion)
    }
}

java.toolchain.languageVersion.set(JavaLanguageVersion.of(target.dependencyJavaVersion))

renamer {
    mappings(forgeDependency.toSrg)
}

val finalJarName = "tkChat-Forge-${target.versionLabel}-$artifactVersion.jar"
val rawJar = tasks.named<Jar>("jar")
val releaseJarFile = if (target.legacyRuntimeMappings) {
    rawJar.configure {
        archiveFileName.set("tkChat-Forge-${target.versionLabel}-$artifactVersion-dev.jar")
    }
    val renamed = renamer.classes("releaseJar", rawJar) {
        output.set(layout.buildDirectory.file("libs/$finalJarName"))
        archiveClassifier.set("")
    }
    renamed.flatMap { it.output }
} else {
    tasks.register("releaseJar") {
        dependsOn(rawJar)
    }
    rawJar.flatMap { it.archiveFile }
}

tasks {
    withType<JavaCompile>().configureEach {
        if (target.dependencyJavaVersion > target.javaVersion) {
            options.release.set(null as Int?)
            sourceCompatibility = target.javaVersion.toString()
            targetCompatibility = target.javaVersion.toString()
        } else {
            options.release.set(target.javaVersion)
        }
    }

    processResources {
        val resourceProperties = mapOf(
            "version" to artifactVersion,
            "minecraftVersionRange" to target.minecraftVersionRange,
            "forgeVersionRange" to target.forgeVersionRange,
            "javaVersion" to target.javaVersion
        )
        inputs.properties(resourceProperties)
        expand(resourceProperties)
    }

    jar {
        if (!target.legacyRuntimeMappings) {
            archiveFileName.set(finalJarName)
        }
        manifest {
            attributes["MixinConfigs"] = "tkchat-forge.mixins.json"
        }
    }
}

modrinth {
    token.set(providers.environmentVariable("MODRINTH_TOKEN"))
    projectId.set(providers.environmentVariable("MODRINTH_PROJECT_ID"))
    versionNumber.set("${project.version}-forge-${target.versionLabel}")
    versionName.set("tkChat Forge ${target.versionLabel} ${project.version}")
    versionType.set(providers.environmentVariable("MODRINTH_VERSION_TYPE").orElse("release"))
    changelog.set(providers.environmentVariable("MODRINTH_CHANGELOG").orElse(
        "See https://github.com/thaddeuskkr/tkChat/releases/tag/v${project.version}"))
    uploadFile.set(releaseJarFile)
    gameVersions.addAll(target.supportedMinecraftVersions)
    detectLoaders.set(false)
    loaders.add("forge")
    dependencies {
        required.project("proxy-compatible-forge")
    }
}
