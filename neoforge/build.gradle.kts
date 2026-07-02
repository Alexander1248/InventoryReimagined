import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.artifacts.ModuleDependency
import org.gradle.api.file.RegularFileProperty
import org.gradle.kotlin.dsl.withGroovyBuilder

plugins {
    id("com.github.johnrengelman.shadow")
}

extensions.getByName("architectury").withGroovyBuilder {
    invokeMethod("platformSetupLoomIde", emptyArray<Any>())
    invokeMethod("neoForge", emptyArray<Any>())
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
    named("developmentNeoForge") {
        extendsFrom(getByName("common"))
    }

    // Files in this configuration will be bundled into your mod using the Shadow plugin.
    // Don't use the `shadow` configuration from the plugin itself as it's meant for excluding files.
    create("shadowBundle") {
        isCanBeResolved = true
        isCanBeConsumed = false
    }
}

repositories {
    maven {
        name = "NeoForged"
        url = uri("https://maven.neoforged.net/releases")
    }
}

dependencies {
    add("neoForge", "net.neoforged:neoforge:${rootProject.property("neoforge_version")}")
    add("modImplementation", "dev.architectury:architectury-neoforge:${rootProject.property("architectury_api_version")}")
    add("modImplementation", "io.wispforest:owo-lib-neoforge:${rootProject.property("owo_neoforge_version")}")

    add("forgeRuntimeLibrary", "blue.endless:jankson:1.2.2")
    add("forgeRuntimeLibrary", "io.wispforest:endec:${rootProject.property("endec_version")}")
    add("forgeRuntimeLibrary", "io.wispforest.endec:netty:${rootProject.property("endec_netty_version")}")
    add("forgeRuntimeLibrary", "io.wispforest.endec:gson:${rootProject.property("endec_gson_version")}")
    add("forgeRuntimeLibrary", "io.wispforest.endec:jankson:${rootProject.property("endec_jankson_version")}")

    add(
        "common",
        project(mapOf("path" to ":common", "configuration" to "namedElements")).also {
            (it as ModuleDependency).isTransitive = false
        },
    )
    add("shadowBundle", project(mapOf("path" to ":common", "configuration" to "transformProductionNeoForge")))
}

tasks.processResources {
    val resourceProperties = mapOf(
        "version" to project.version,
        "minecraft_version_range" to project.property("neoforge_minecraft_version_range"),
        "neoforge_version_range" to project.property("neoforge_version_range"),
        "architectury_api_version" to project.property("architectury_api_version"),
        "owo_version" to project.property("owo_neoforge_version")
    )

    inputs.properties(resourceProperties)

    filesMatching("META-INF/neoforge.mods.toml") {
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
