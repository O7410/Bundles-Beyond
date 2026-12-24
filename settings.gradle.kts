pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.minecraftforge.net")
        maven("https://maven.architectury.dev")
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10-alpha.10"
}

val versions = listOf("1.21.3", "1.21.4", "1.21.8", "1.21.10", "1.21.11", "26.1", "26.2", "26.3", "26.4")

stonecutter {
    create(rootProject) {
        for (version in versions) {
            version("$version-fabric", version)
            version("$version-neoforge", version)
        }
        vcsVersion = "${versions.last()}-fabric"
    }
}