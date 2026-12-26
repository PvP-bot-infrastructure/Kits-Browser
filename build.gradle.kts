import java.net.URI

plugins {
    java
}

group = "ru.stepan1411"
version = "1.0.0"

base {
    archivesName.set("kits_browser-paper")
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(17)
}

tasks.processResources {
    val modVersion = project.version.toString()
    inputs.property("version", modVersion)
    filesMatching("plugin.yml") {
        expand("version" to modVersion)
    }
}

tasks.withType<Jar>().configureEach {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_kits_browser" }
    }
}

val paperVersion = providers.gradleProperty("paperMcVersion").orElse("26.3")
val paperPort = providers.gradleProperty("paperPort").orElse("25565")
val runDirectory = layout.projectDirectory.dir("run").asFile
val paperJarName = "paper-${paperVersion.get()}.jar"
val jarTask = tasks.named<org.gradle.api.tasks.bundling.Jar>("jar")

val prepareRun by tasks.registering {
    group = "run"
    description = "Prepares run/: downloads Paper ${paperVersion.get()}, accepts EULA, writes server.properties and installs the plugin jar."
    dependsOn(jarTask)
    outputs.upToDateWhen { false }
    doLast {
        runDirectory.mkdirs()
        File(runDirectory, "plugins").mkdirs()
        jarTask.get().archiveFile.get().asFile.copyTo(File(runDirectory, "plugins/kits_browser.jar"), overwrite = true)
        val eula = File(runDirectory, "eula.txt")
        if (!eula.exists()) {
            eula.writeText("eula=true\n")
        }
        val properties = File(runDirectory, "server.properties")
        if (!properties.exists()) {
            properties.writeText(
                "online-mode=false\n" +
                    "server-port=${paperPort.get()}\n" +
                    "motd=KitsBrowser dev server\n"
            )
        }
        val version = paperVersion.get()
        val pvpBotDirs = listOf(rootProject.projectDir, rootProject.projectDir.parentFile.resolve("Kits Browser"))
        val pvpBotJar = pvpBotDirs.asSequence()
            .mapNotNull { it.listFiles()?.toList() }
            .flatten()
            .firstOrNull { it.isFile && it.name.startsWith("PvpBot-") && !it.name.contains("Fabric") && it.name.endsWith("-$version.jar") }
        if (pvpBotJar != null) {
            pvpBotJar.copyTo(File(runDirectory, "plugins/PvpBot.jar"), overwrite = true)
            logger.lifecycle("Installed ${pvpBotJar.name} into run/plugins/PvpBot.jar")
        }
        val paperFile = File(runDirectory, paperJarName)
        if (!paperFile.exists()) {
            val api = "https://fill.papermc.io/v3/projects/paper/versions/$version/builds"
            val body = URI.create(api).toURL().openStream().use { it.readBytes().toString(Charsets.UTF_8) }
            val match = Regex("\"server:default\"\\s*:\\s*\\{[\\s\\S]*?\"url\"\\s*:\\s*\"([^\"]+)\"").find(body)
                ?: throw GradleException("Could not find a Paper build for version $version")
            val url = match.groupValues[1]
            logger.lifecycle("Downloading Paper $version from $url")
            URI.create(url).toURL().openStream().use { input ->
                paperFile.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}

tasks.register<Exec>("runServer") {
    group = "run"
    description = "Runs a local Paper ${paperVersion.get()} server with the built plugin (use -PpaperMcVersion=... and -PpaperPort=...)."
    dependsOn(prepareRun)
    workingDir(runDirectory)
    val javaName = if (System.getProperty("os.name").lowercase().contains("win")) "java.exe" else "java"
    commandLine(
        File(System.getProperty("java.home"), "bin/$javaName").absolutePath,
        "-Xmx1536M",
        "-jar",
        paperJarName,
        "--nogui"
    )
    standardInput = System.`in`
    isIgnoreExitValue = true
}
