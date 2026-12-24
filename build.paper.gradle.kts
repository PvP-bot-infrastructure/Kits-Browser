plugins {
    id("java")
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}"

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:${sc.properties["paper_api"]}")
}

java {
    withSourcesJar()
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(requiredJava.majorVersion.toInt())
}

tasks {
    processResources {
        val modVersion = project.version.toString()
        val apiVersion = sc.properties["api_version"].toString()
        inputs.property("version", modVersion)
        inputs.property("api_version", apiVersion)
        filesMatching("plugin.yml") {
            expand("version" to modVersion, "api_version" to apiVersion)
        }
    }
    withType<Jar> {
        from(rootProject.file("LICENSE")) {
            rename { "${it}_${sc.properties["mod.id"]}" }
        }
    }
}
