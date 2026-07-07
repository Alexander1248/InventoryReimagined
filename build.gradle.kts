import org.gradle.api.JavaVersion
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.compile.JavaCompile
import net.fabricmc.loom.LoomGradleExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withGroovyBuilder

plugins {
    id("dev.architectury.loom") version "1.14.476" apply false
    id("architectury-plugin") version "3.4-SNAPSHOT"
    id("com.github.johnrengelman.shadow") version "8.1.1" apply false
}

val minecraftVersion = providers.gradleProperty("minecraft_version").get()
val mavenGroup = providers.gradleProperty("maven_group").get()
val modVersion = providers.gradleProperty("mod_version").get()

extensions.configure<Any>("architectury") {
    withGroovyBuilder {
        setProperty("minecraft", minecraftVersion)
    }
}

allprojects {
    group = mavenGroup
    version = modVersion
}

subprojects {
    apply(plugin = "dev.architectury.loom")
    apply(plugin = "architectury-plugin")
    apply(plugin = "maven-publish")

    extensions.configure<BasePluginExtension> {
        archivesName.set("${rootProject.property("archives_name")}-$name-${rootProject.property("minecraft_version")}")
    }

    repositories {
        // Add repositories to retrieve artifacts from in here.
        // You should only use this when depending on other mods because
        // Loom adds the essential maven repositories to download Minecraft and libraries from automatically.
        // See https://docs.gradle.org/current/userguide/declaring_repositories.html
        // for more information about repositories.

        maven {
            name = "Sinytra"
            url = uri("https://maven.sinytra.org")
        }
        maven(url = "https://maven.wispforest.io/releases/")
        maven(url = "https://maven.terraformersmc.com/releases/")
        maven(url = "https://maven.shedaniel.me/")
        maven(url = "https://maven.blamejared.com/")
    }

    dependencies {
        add("minecraft", "net.minecraft:minecraft:${rootProject.property("minecraft_version")}")
        add("mappings", LoomGradleExtension.get(project).officialMojangMappings())
    }

    extensions.configure<JavaPluginExtension> {
        // Loom will automatically attach sourcesJar to a RemapSourcesJar task and to the "build" task
        // if it is present.
        // If you remove this line, sources will not be generated.
        withSourcesJar()

        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(21)
    }

    configure<PublishingExtension> {
        publications {
            create<MavenPublication>("mavenJava") {
                artifactId = extensions.getByType<org.gradle.api.plugins.BasePluginExtension>().archivesName.get()
                from(components["java"])
            }
        }

        repositories {
            // Add repositories to publish to here.
            // Notice: This block does NOT have the same function as the block in the top level.
            // The repositories here will be used for publishing your artifact, not for
            // retrieving dependencies.
        }
    }
}
