import org.gradle.kotlin.dsl.withGroovyBuilder

extensions.getByName("architectury").withGroovyBuilder {
    invokeMethod("common", arrayOf(rootProject.property("enabled_platforms").toString().split(",")))
}

dependencies {
    // We depend on Fabric Loader here to use the Fabric @Environment annotations,
    // which get remapped to the correct annotations on each platform.
    // Do NOT use other classes from Fabric Loader.
    add("modImplementation", "net.fabricmc:fabric-loader:${rootProject.property("fabric_loader_version")}")
    add("modImplementation", "dev.architectury:architectury:${rootProject.property("architectury_api_version")}")

    val owoLib = "io.wispforest:owo-lib:${rootProject.property("owo_fabric_version")}"
    add("modImplementation", owoLib)
    add("annotationProcessor", owoLib)

    add("modCompileOnly", "dev.emi:emi-fabric:${rootProject.property("emi_version")}:api")
    add("compileOnly", "mezz.jei:jei-1.21.1-common-api:${rootProject.property("jei_version")}")
    add("modCompileOnly", "me.shedaniel:RoughlyEnoughItems-api-fabric:${rootProject.property("rei_version")}")
}
