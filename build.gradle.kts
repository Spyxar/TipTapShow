import net.fabricmc.loom.api.LoomGradleExtensionAPI

plugins {
    id("java-library")
    id("maven-publish")
    // Applied below, as the variant depends on the Minecraft version
    id("net.fabricmc.fabric-loom") apply false
}

// Minecraft is no longer obfuscated since 26.1, older versions need the remapping Loom variant
val obfuscated = stonecutter.eval(stonecutter.current.version, "<26.1")
val javaVersion = if (obfuscated) 21 else 25

apply(plugin = if (obfuscated) "fabric-loom" else "net.fabricmc.fabric-loom")
val loom = extensions.getByType<LoomGradleExtensionAPI>()

version = "${project.property("mod_version")}+${stonecutter.current.version}"
group = "${project.property("maven_group")}"

base {
    archivesName = "${project.property("archives_base_name")}"
}

repositories {
    //ModMenu
    maven(url = "https://maven.terraformersmc.com/releases/")
    //YACL
    maven(url = "https://maven.isxander.dev/releases") {
        name = "Xander Maven"
    }
}

dependencies {
    val modImplementation = if (obfuscated) "modImplementation" else "implementation"

    "minecraft"("com.mojang:minecraft:${stonecutter.current.project}")
    if (obfuscated)
    {
        "mappings"(loom.officialMojangMappings())
    }
    modImplementation("net.fabricmc:fabric-loader:${project.property("loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_version")}")

    //ModMenu
    modImplementation("com.terraformersmc:modmenu:${property("modmenu_version")}")

    //YACL
    modImplementation("dev.isxander:yet-another-config-lib:${property("yacl_version")}")
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("minecraft", stonecutter.current.version)

    filesMatching("fabric.mod.json") {
        expand(
            "version" to project.version,
            "minecraft_version" to stonecutter.current.version,
            "loader_version" to "${project.property("loader_version")}"
        )
    }
}

loom.apply {
    runConfigs.all {
        ideConfigGenerated(true) // Run configurations are not created for subprojects by default
        runDirectory = rootProject.file("run") // Use a shared run folder and create separate worlds
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaVersion)
}

tasks.register<Copy>("buildAndCollect") {
    description = "Builds the version jar into a shared folder in `build/libs/{mod version}/`"
    group = "build"
    from(tasks.named<AbstractArchiveTask>(if (obfuscated) "remapJar" else "jar").map { it.archiveFile })
    into(rootProject.layout.buildDirectory.file("/libs/${project.property("mod_version")}"))
}
tasks.named("build") { dependsOn("buildAndCollect") }

java {
    withSourcesJar()

    targetCompatibility = JavaVersion.toVersion(javaVersion)
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
}

tasks.jar {
    inputs.property("archivesName", project.base.archivesName)

    from(rootProject.file("LICENSE")) {
        rename { name ->
            "${name}_${inputs.properties["archivesName"]}"
        }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "${project.property("archives_base_name")}"
            from(components["java"])
        }
    }

    repositories {
    }
}