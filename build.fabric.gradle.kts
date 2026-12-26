plugins {
    id("dev.kikugie.loom-back-compat")
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = "${sc.properties["mod.id"]}"

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    implementation("org.yaml:snakeyaml:2.6")
    include("org.yaml:snakeyaml:2.6")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
    }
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
        val minecraftCompat = sc.properties["mod.mc_compat"].toString()
        val loaderVersion = sc.properties["deps.fabric_loader"].toString()
        val javaVersion = sc.properties["mod.java_version"].toString()

        inputs.property("version", modVersion)
        inputs.property("minecraft_version", minecraftCompat)
        inputs.property("loader_version", loaderVersion)
        inputs.property("java_version", javaVersion)

        filesMatching("fabric.mod.json") {
            expand(
                "version" to modVersion,
                "minecraft_version" to minecraftCompat,
                "loader_version" to loaderVersion,
                "java_version" to javaVersion
            )
        }
    }

    withType<Jar> {
        from(rootProject.file("LICENSE")) {
            rename { "${it}_${sc.properties["mod.id"]}" }
        }
    }

    val preparePvpBot = register("preparePvpBot") {
        group = "run"
        description = "Installs PvpBot-Fabric for this Minecraft version into run/mods before launching the dev server."
        doLast {
            val mods = rootProject.file("run/mods")
            mods.mkdirs()
            val version = sc.current.version
            val jar = rootProject.file("PvpBot-Fabric-4.0.1-$version.jar")
            val candidates = mods.listFiles()?.filter { it.isFile && it.name.startsWith("PvpBot-Fabric-") }.orEmpty()
            candidates.forEach { it.delete() }
            if (jar.isFile) {
                mods.listFiles()?.filter { it.isFile && (it.name.startsWith("PVP_bot-") || it.name.startsWith("herobot-")) }?.forEach { it.delete() }
                jar.copyTo(File(mods, jar.name), overwrite = true)
                logger.lifecycle("Installed ${jar.name} into run/mods")
            } else {
                logger.lifecycle("PvpBot-Fabric-4.0.1-$version.jar not found in project root; run/mods left without PvpBot")
            }
        }
    }
    matching { it.name == "runServer" || it.name == "runClient" }.configureEach {
        dependsOn(preparePvpBot)
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds the mod jar and copies it to build/libs/{mod version}/"

        inputs.property("version", sc.properties["mod.version"])
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.dir("libs/${sc.properties["mod.version"]}"))
    }
}
