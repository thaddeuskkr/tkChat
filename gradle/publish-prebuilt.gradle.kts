import com.modrinth.minotaur.dependencies.ModDependency
import java.util.Properties

plugins {
    base
    id("com.modrinth.minotaur")
}

val stage = rootProject.file(providers.gradleProperty("prebuiltReleaseDir").get()).resolve(project.name)
val metadataFile = stage.resolve("modrinth.properties")
check(metadataFile.isFile) { "Missing release metadata for ${project.path}: $metadataFile" }
val metadata = Properties().apply { metadataFile.inputStream().use { load(it) } }
fun metadataValue(key: String) = checkNotNull(metadata.getProperty(key)?.takeIf { it.isNotBlank() }) {
    "Missing $key in $metadataFile"
}

val artifactVersion = project.version.toString()
val jarName = metadataValue("file")
check(jarName.matches(Regex("tkChat-[A-Za-z0-9.-]+-${Regex.escape(artifactVersion)}\\.jar"))) {
    "Invalid release artifact for ${project.path}: $jarName"
}
val artifact = stage.resolve(jarName)
check(artifact.isFile) { "Missing release artifact for ${project.path}: $artifact" }
val releaseNumber = metadataValue("versionNumber")
check(releaseNumber.startsWith("$artifactVersion-")) {
    "Unexpected Modrinth version for ${project.path}: $releaseNumber"
}
val projectDependencies = metadata.stringPropertyNames().filter { it.startsWith("dependency.") }.sorted()
    .flatMap { key ->
        val type = key.removePrefix("dependency.")
        metadataValue(key).split(',').map { ModDependency(it, type) }
    }

modrinth {
    token.set(providers.environmentVariable("MODRINTH_TOKEN"))
    projectId.set(providers.environmentVariable("MODRINTH_PROJECT_ID"))
    versionType.set(providers.environmentVariable("MODRINTH_VERSION_TYPE").orElse("release"))
    changelog.set(providers.environmentVariable("MODRINTH_CHANGELOG"))
    uploadFile.set(artifact)
    versionNumber.set(releaseNumber)
    versionName.set(metadataValue("versionName"))
    gameVersions.set(metadataValue("gameVersions").split(','))
    loaders.set(metadataValue("loaders").split(','))
    detectLoaders.set(false)
    dependencies.addAll(projectDependencies)
}
