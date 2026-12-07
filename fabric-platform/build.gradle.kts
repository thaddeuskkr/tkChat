import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.fabricmc.loom.task.RemapJarTask

plugins {
    java
    id("com.modrinth.minotaur")
}

val targets = mapOf(
    "fabric-1-21" to ("1.21" to "0.102.0+1.21"),
    "fabric-26-1" to ("26.1" to "0.145.1+26.1"),
    "fabric-26-2" to ("26.2" to "0.155.2+26.2"),
    "fabric-26-3" to ("26.3" to "0.161.0+26.3"),
    "fabric-26-4-rc-1" to ("26.4-rc-1" to "0.169.1+26.4")
)
val (minecraftVersion, fabricApiVersion) = requireNotNull(targets[project.name]) {
    "No Fabric target is configured for ${project.name}"
}
val supportedMinecraftVersions = when (minecraftVersion) {
    "1.21" -> listOf(
            "1.21", "1.21.1", "1.21.2", "1.21.3", "1.21.4", "1.21.5",
            "1.21.6", "1.21.7", "1.21.8", "1.21.9", "1.21.10", "1.21.11"
        )
    "26.1" -> listOf("26.1", "26.1.1", "26.1.2")
    else -> listOf(minecraftVersion)
}
val artifactMinecraftVersion = if (supportedMinecraftVersions.size > 1) {
    "$minecraftVersion.x"
} else {
    minecraftVersion
}
val minecraftDependency = when (minecraftVersion) {
    "1.21" -> ">=1.21 <=1.21.11"
    "26.1" -> ">=26.1 <=26.1.2"
    // Fabric Loader normalizes calendar release candidates from -rc-N to -rc.N.
    else -> "=${minecraftVersion.replace("-rc-", "-rc.")}"
}
val javaVersion = if (minecraftVersion.startsWith("26.")) 25 else 21
val modernMinecraft = minecraftVersion.startsWith("26.")
val releaseCandidate = minecraftVersion.contains("-rc-")
val fabricLoaderVersion = when (minecraftVersion) {
    "1.21" -> "0.15.11"
    "26.3" -> "0.19.5"
    "26.4-rc-1" -> "0.20.1"
    else -> "0.19.0"
}
val textPlaceholderApiVersion = when (minecraftVersion) {
    "1.21" -> "U5bhVym2" // 2.4.2+1.21
    "26.1" -> "b3IPAHgB" // 3.0.0+26.1
    "26.2" -> "NDqH16LT" // 3.1.0-beta.1+26.2
    "26.4-rc-1" -> "JQNA7QrS" // 3.3.0+26.4
    else -> "lXytLqWj" // 3.2.0+26.3
}
val artifactVersion = project.version.toString()

pluginManager.apply(if (modernMinecraft) "net.fabricmc.fabric-loom" else "fabric-loom")

base.archivesName.set("tkChat-Fabric-$artifactMinecraftVersion")

sourceSets {
    main {
        val bridgeSources = when {
            modernMinecraft -> "fabric-platform/src/modern/java"
            else -> "fabric-platform/src/mc_1_21/java"
        }
        java.setSrcDirs(listOf(
            rootProject.file("fabric-platform/src/main/java"),
            rootProject.file(bridgeSources),
            rootProject.file("placeholder-bridge/src/main/java"),
            rootProject.file("placeholder-bridge/src/adventure/java")
        ))
        resources.setSrcDirs(listOf(rootProject.file("fabric-platform/src/main/resources")))
    }
    test {
        java.setSrcDirs(listOf(rootProject.file("fabric-platform/src/test/java")))
        resources.setSrcDirs(listOf(rootProject.file("fabric-platform/src/test/resources")))
    }
}

dependencies {
    add("minecraft", "com.mojang:minecraft:$minecraftVersion")
    if (!modernMinecraft) {
        add("mappings", project.extensions.getByType<LoomGradleExtensionAPI>().officialMojangMappings())
    }
    val modConfiguration = if (modernMinecraft) "implementation" else "modImplementation"
    add(modConfiguration, "net.fabricmc:fabric-loader:$fabricLoaderVersion")
    add(modConfiguration, "net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    add(if (modernMinecraft) "compileOnly" else "modCompileOnly",
        "maven.modrinth:placeholder-api:$textPlaceholderApiVersion")
    compileOnly("net.kyori:adventure-text-minimessage:4.19.0")
    compileOnly("net.kyori:adventure-text-serializer-gson:4.19.0")
    testImplementation(platform("org.junit:junit-bom:6.0.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core:5.24.0")
    testRuntimeOnly("net.fabricmc:fabric-loader-junit:$fabricLoaderVersion")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java.toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))

val prepareTestRuntime = tasks.register<Copy>("prepareTestRuntime") {
    from(rootProject.file("fabric-platform/src/test/config"))
    into(layout.buildDirectory.dir("test-run/config"))
}

tasks {
    test {
        dependsOn(prepareTestRuntime)
        include("**/*Test.class")
        workingDir(layout.buildDirectory.dir("test-run"))
        systemProperty("fabric.side", "server")
    }
    withType<JavaCompile>().configureEach {
        options.release.set(javaVersion)
    }
    processResources {
        val resourceProperties = mapOf(
            "version" to artifactVersion,
            "minecraftVersion" to minecraftVersion,
            "minecraftDependency" to minecraftDependency,
            "javaVersion" to javaVersion,
            "fabricApiVersion" to fabricApiVersion,
            "fabricLoaderVersion" to fabricLoaderVersion
        )
        inputs.properties(resourceProperties)
        expand(resourceProperties)
    }
    if (modernMinecraft) {
        jar {
            archiveFileName.set("tkChat-Fabric-$artifactMinecraftVersion-$artifactVersion.jar")
        }
    } else {
        named<RemapJarTask>("remapJar") {
            archiveFileName.set("tkChat-Fabric-$artifactMinecraftVersion-$artifactVersion.jar")
        }
    }
}

if (releaseCandidate) {
    tasks.named("modrinth") {
        enabled = false
    }
}

extra["modrinthProjectDependencies"] = mapOf(
    "required" to listOf("fabric-api", "fabricproxy-lite", "signedvelocity"),
    "optional" to buildList {
        add("placeholder-api")
        if (minecraftVersion != "26.3") {
            add("miniplaceholders")
        }
    }
)

modrinth {
    token.set(providers.environmentVariable("MODRINTH_TOKEN"))
    projectId.set(providers.environmentVariable("MODRINTH_PROJECT_ID"))
    versionNumber.set("${project.version}-fabric-$artifactMinecraftVersion")
    versionName.set("tkChat Fabric $artifactMinecraftVersion ${project.version}")
    versionType.set(providers.environmentVariable("MODRINTH_VERSION_TYPE").orElse("release"))
    changelog.set(providers.environmentVariable("MODRINTH_CHANGELOG").orElse(
            "See https://github.com/thaddeuskkr/tkChat/releases/tag/v${project.version}"))
    uploadFile.set(if (modernMinecraft) {
        tasks.named<Jar>("jar")
    } else {
        tasks.named<RemapJarTask>("remapJar")
    })
    gameVersions.addAll(supportedMinecraftVersions)
    detectLoaders.set(false)
    loaders.add("fabric")
}
