pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven(url = "https://maven.fabricmc.net/")
        maven(url = "https://maven.kikugie.dev/snapshots")
    }
    plugins {
        id("net.fabricmc.fabric-loom") version providers.gradleProperty("loom_version").get()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
}

stonecutter {
    create(rootProject) {
        versions("26.4.1", "26.3", "26.2", "26.1.2", "1.21.11", "1.21.10", "1.21.8", "1.21.4")
        vcsVersion = "26.4.1"
    }
}