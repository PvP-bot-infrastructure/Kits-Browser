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
    id("dev.kikugie.loom-back-compat") version "0.4.3"
}

rootProject.name = "kits_browser"

val unqualifiedRunRequested = gradle.startParameter.taskRequests.any { request ->
    request.args.any { it == "runClient" || it == "runServer" }
}

stonecutter {
    create(rootProject) {
        if (unqualifiedRunRequested) {
            versions("26.3").buildscript("build.fabric.gradle.kts")
        } else {
            versions("1.21.11", "26.1", "26.2", "26.3", "26.4").buildscript("build.fabric.gradle.kts")
        }
        vcsVersion = "26.3"
    }
}
