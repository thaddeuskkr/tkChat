pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.minecraftforge.net/")
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://maven.fabricmc.net/")
        maven("https://mvn-repo.arim.space/affero-gpl3/")
        maven("https://mvn-repo.arim.space/lesser-gpl3/")
        maven("https://repo.extendedclip.com/releases/") {
            content { includeGroup("me.clip") }
        }
        maven("https://api.modrinth.com/maven") {
            content { includeModule("maven.modrinth", "placeholder-api") }
        }
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("fabric-loom") version "1.17.16"
}

rootProject.name = "tkChat"

include("core", "velocity")

val paperTargets = listOf("1.21", "26.1", "26.2", "26.3")

paperTargets.forEach { targetFamily ->
    val projectName = "paper-$targetFamily"
    include(projectName)
    project(":$projectName").projectDir = file("paper-targets/$projectName")
    project(":$projectName").buildFileName = "../../paper-platform/build.gradle.kts"
}

val fabricTargets = listOf("1.21", "26.1", "26.2", "26.3")

fabricTargets.forEach { minecraftVersion ->
    val projectName = "fabric-${minecraftVersion.replace('.', '-')}"
    include(projectName)
    project(":$projectName").projectDir = file("fabric-targets/$projectName")
    project(":$projectName").buildFileName = "../../fabric-platform/build.gradle.kts"
}

val forgeTargets = listOf(
    "1.20",
    "1.20.1",
    "1.20.2",
    "1.20.3",
    "1.20.4",
    "1.20.6",
    "1.21-legacy",
    "1.21-modern",
    "1.21.11",
    "26.1",
    "26.2",
    "26.3"
)

forgeTargets.forEach { targetFamily ->
    val projectName = "forge-$targetFamily"
    include(projectName)
    project(":$projectName").projectDir = file("forge-targets/$projectName")
    project(":$projectName").buildFileName = "../../forge-platform/build.gradle.kts"
}
