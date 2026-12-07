import com.modrinth.minotaur.ModrinthExtension
import com.modrinth.minotaur.dependencies.ModDependency
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import java.util.Properties

plugins {
    java
    id("com.gradleup.shadow") version "9.5.1" apply false
    id("com.modrinth.minotaur") version "2.9.0" apply false
    id("net.minecraftforge.gradle") version "7.0.36" apply false
    id("net.minecraftforge.renamer") version "1.1.2" apply false
}

abstract class VerifyReleaseVersion : DefaultTask() {
    @get:Input
    abstract val releaseTag: Property<String>

    @get:Input
    abstract val expectedVersion: Property<String>

    @TaskAction
    fun verify() {
        val tag = releaseTag.get().trim()
        if (tag.isNotEmpty()) {
            val taggedVersion = tag.removePrefix("v")
            check(taggedVersion == expectedVersion.get()) {
                "Release tag $tag does not match projectVersion ${expectedVersion.get()}"
            }
        }
    }
}

abstract class WriteReleaseMetadata : DefaultTask() {
    @get:Input
    abstract val metadata: MapProperty<String, String>

    @get:OutputFile
    abstract val destination: RegularFileProperty

    @TaskAction
    fun write() {
        val output = destination.get().asFile
        output.parentFile.mkdirs()
        val properties = Properties()
        properties.putAll(metadata.get())
        output.outputStream().use { properties.store(it, null) }
    }
}

group = "dev.tkkr.tkchat"
version = providers.gradleProperty("projectVersion").get()

allprojects {
    group = rootProject.group
    version = rootProject.version
}

subprojects {
    plugins.withType<JavaPlugin> {
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(21))
            withSourcesJar()
        }

        tasks.withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
            options.release.set(21)
            options.compilerArgs.add("-parameters")
        }

        tasks.withType<Test>().configureEach {
            useJUnitPlatform()
        }
    }
}

val prebuiltRelease = providers.gradleProperty("prebuiltReleaseDir").isPresent
val ciReleaseDirectory = layout.buildDirectory.dir("ci-release")

fun releaseJarTask(projectName: String): String? = when {
    projectName == "velocity" -> "shadowJar"
    projectName.startsWith("paper-") || projectName.startsWith("fabric-26-") -> "jar"
    projectName.startsWith("fabric-") -> "remapJar"
    projectName.startsWith("forge-") -> "releaseJar"
    else -> null
}

if (!prebuiltRelease) {
    subprojects {
        if (!name.contains("-rc-")) {
            plugins.withId("com.modrinth.minotaur") {
                val modrinth = extensions.getByType<ModrinthExtension>()
                afterEvaluate {
                    @Suppress("UNCHECKED_CAST")
                    val dependencies = extra["modrinthProjectDependencies"] as Map<String, List<String>>
                    modrinth.dependencies.addAll(dependencies.flatMap { (type, ids) ->
                        ids.map { ModDependency(it, type) }
                    })

                    val releaseMetadata = tasks.register<WriteReleaseMetadata>("writeReleaseMetadata") {
                        metadata.put("file", modrinth.file.map { it.asFile.name })
                        metadata.put("versionNumber", modrinth.versionNumber)
                        metadata.put("versionName", modrinth.versionName)
                        metadata.put("gameVersions", modrinth.gameVersions.map { it.joinToString(",") })
                        metadata.put("loaders", modrinth.loaders.map { it.joinToString(",") })
                        metadata.putAll(dependencies.mapKeys { (type, _) -> "dependency.$type" }
                            .mapValues { (_, ids) -> ids.joinToString(",") })
                        destination.set(layout.buildDirectory.file("release-metadata/modrinth.properties"))
                    }
                    val targetName = name
                    val targetDirectory = ciReleaseDirectory.map { it.dir(targetName) }
                    tasks.register<Sync>("stageReleaseArtifact") {
                        dependsOn(requireNotNull(releaseJarTask(targetName)))
                        from(modrinth.file)
                        from(releaseMetadata.flatMap { it.destination })
                        into(targetDirectory)
                    }
                }
            }
        }
    }
}

val releaseProjects = subprojects.filterNot { it.name.contains("-rc-") }

tasks.register<Sync>("releaseArtifacts") {
    group = "build"
    description = "Builds the Velocity, Paper, Fabric, and Forge release jars."
    dependsOn(gradle.includedBuilds.map { it.task(":build") })
    dependsOn(releaseProjects.mapNotNull { project ->
        releaseJarTask(project.name)?.let { "${project.path}:$it" }
    })
    from(releaseProjects.map { it.layout.buildDirectory.dir("libs") })
    include("tkChat-*-${project.version}.jar")
    exclude("*-dev.jar", "*-sources.jar")
    into(layout.buildDirectory.dir("releases/${project.version}"))
}

tasks.register<VerifyReleaseVersion>("verifyReleaseVersion") {
    group = "verification"
    description = "Checks that the release tag matches projectVersion."
    releaseTag.set(providers.environmentVariable("RELEASE_TAG").orElse(""))
    expectedVersion.set(project.version.toString())
}

tasks.register("publishModrinth") {
    group = "publishing"
    description = "Publishes the Velocity, Paper, Fabric, and Forge release jars to Modrinth."
    dependsOn("verifyReleaseVersion")
    dependsOn(
        releaseProjects
            .filter { project ->
                project.name == "velocity"
                        || project.name.startsWith("paper-")
                        || project.name.startsWith("fabric-")
                        || project.name.startsWith("forge-")
            }
            .map { project -> "${project.path}:modrinth" }
    )
}
