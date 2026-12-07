import org.gradle.api.provider.Property
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    id("com.vanniktech.maven.publish") version "0.37.0" apply false
}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}

val secretKeys = listOf(
    "mavenCentralUsername",
    "mavenCentralPassword",
    "signing.keyId",
    "signing.password",
    "signing.secretKeyRingFile",
    "signingInMemoryKey",
    "signingInMemoryKeyId",
    "signingInMemoryKeyPassword",
    "MAPS_API_KEY"
)

subprojects {
    secretKeys.forEach { key ->
        if (!project.hasProperty(key)) {
            localProperties.getProperty(key)?.takeIf { it.isNotBlank() }?.let { value ->
                project.extensions.extraProperties.set(key, value)
            }
        }
    }
}

@Suppress("UNCHECKED_CAST")
gradle.sharedServices.registrations.configureEach {
    if (name == "maven-central-build-service") {
        localProperties.getProperty("mavenCentralUsername")?.takeIf { it.isNotBlank() }?.let { value ->
            val prop = parameters.javaClass.getMethod("getRepositoryUsername").invoke(parameters) as Property<String>
            prop.set(providers.gradleProperty("mavenCentralUsername").orElse(value))
        }
        localProperties.getProperty("mavenCentralPassword")?.takeIf { it.isNotBlank() }?.let { value ->
            val prop = parameters.javaClass.getMethod("getRepositoryPassword").invoke(parameters) as Property<String>
            prop.set(providers.gradleProperty("mavenCentralPassword").orElse(value))
        }
    }
}
