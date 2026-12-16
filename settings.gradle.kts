pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.neoforged.net/releases") { name = "NeoForged" }
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
}

stonecutter {
    kotlinController = true
    create(rootProject) {
        fun match(mcVersion: String, vararg loaders: String) {
            for (loader in loaders) {
                version("$mcVersion-$loader", mcVersion)
                    .buildscript("build.$loader.gradle.kts")
            }
        }

        match("26.1.2", "fabric", "neoforge")
        match("26.2", "fabric", "neoforge")
        match("26.3", "fabric", "neoforge")
        match("26.4", "fabric", "neoforge")

        vcsVersion = "26.4-fabric"
    }
}

rootProject.name = "DuperAutoWalk"
