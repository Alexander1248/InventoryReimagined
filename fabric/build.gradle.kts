import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.file.RegularFileProperty
import org.gradle.kotlin.dsl.withGroovyBuilder

plugins {
    id("com.github.johnrengelman.shadow")
}

extensions.getByName("architectury").withGroovyBuilder {
    invokeMethod("platformSetupLoomIde", emptyArray<Any>())
    invokeMethod("fabric", emptyArray<Any>())
}

configurations {
    create("common") {
        isCanBeResolved = true
        isCanBeConsumed = false
    }

    named("compileClasspath") {
        extendsFrom(getByName("common"))
    }
    named("runtimeClasspath") {
        extendsFrom(getByName("common"))
    }
    named("developmentFabric") {
        extendsFrom(getByName("common"))
    }

    // Files in this configuration will be bundled into your mod using the Shadow plugin.
    // Don't use the `shadow` configuration from the plugin itself as it's meant for excluding files.
    create("shadowBundle") {
        isCanBeResolved = true
        isCanBeConsumed = false
    }
}

dependencies {
    add("modImplementation", "net.fabricmc:fabric-loader:${rootProject.property("fabric_loader_version")}")
    add("modImplementation", "net.fabricmc.fabric-api:fabric-api:${rootProject.property("fabric_api_version")}")
    add("modImplementation", "dev.architectury:architectury-fabric:${rootProject.property("architectury_api_version")}")
    add("modImplementation", "io.wispforest:owo-lib:${rootProject.property("owo_fabric_version")}")

    add(
        "common",
        project(mapOf("path" to ":common", "configuration" to "namedElements")).also {
            (it as ModuleDependency).isTransitive = false
        },
    )
    add("shadowBundle", project(mapOf("path" to ":common", "configuration" to "transformProductionFabric")))
}

tasks.processResources {
    val resourceProperties = mapOf(
        "version" to project.version,
        "minecraft_version_range" to project.property("fabric_minecraft_version_range"),
        "fabric_loader_version_range" to project.property("fabric_loader_version_range"),
        "architectury_api_version" to project.property("architectury_api_version"),
        "owo_version" to project.property("owo_fabric_version")
    )

    inputs.properties(resourceProperties)

    filesMatching("fabric.mod.json") {
        expand(resourceProperties)
    }
}

val shadowJar = tasks.named<ShadowJar>("shadowJar") {
    configurations = listOf(project.configurations.getByName("shadowBundle"))
    archiveClassifier.set("dev-shadow")
}

tasks.named("remapJar") {
    dependsOn(shadowJar)
    val inputProperty = javaClass.getMethod("getInput").invoke(this) as RegularFileProperty
    inputProperty.set(shadowJar.flatMap { it.archiveFile })
}
