pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"
}

rootProject.name = "kits_browser-paper"

stonecutter {
    create(rootProject) {
        versions("1.21.11", "26.1.2", "26.2", "26.3", "26.4.1").buildscript("build.paper.gradle.kts")
        vcsVersion = "26.3"
    }
}
