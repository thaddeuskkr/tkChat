import groovy.json.JsonSlurper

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
    id("fabric-loom") version "1.19.7"
}

rootProject.name = "tkChat"

val prebuiltRelease = providers.gradleProperty("prebuiltReleaseDir").isPresent
val releaseBuildProjects = providers.gradleProperty("releaseBuildProjects").orNull
    ?.split(' ')?.map { it.removePrefix(":") }?.toSet()
fun buildsTarget(name: String) = releaseBuildProjects == null || name in releaseBuildProjects

include(listOf("core", "velocity").filter(::buildsTarget))

val targetManifest = providers.fileContents(layout.settingsDirectory.file("gradle/platform-targets.json")).asText.get()
val platformTargets = JsonSlurper().parseText(targetManifest) as Map<*, *>

platformTargets.forEach { (platform, targets) ->
    (targets as List<*>).map { it as String }
        .filter(::buildsTarget)
        .filterNot { prebuiltRelease && it.contains("-rc-") }
        .forEach { target ->
            include(target)
            project(":$target").apply {
                projectDir = file("$platform-targets/$target")
                buildFileName = "../../$platform-platform/build.gradle.kts"
            }
        }
}

if (prebuiltRelease) {
    val publishScript = file("gradle/publish-prebuilt.gradle.kts").toPath()
    rootProject.children.filter { it.name != "core" }.forEach { target ->
        target.buildFileName = target.projectDir.toPath().relativize(publishScript).toString()
    }
}
