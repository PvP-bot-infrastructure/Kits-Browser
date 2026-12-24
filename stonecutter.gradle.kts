stonecutter active "26.3" /* [SC] DO NOT EDIT */

stonecutter parameters {
    properties {
        tags(current.version)
    }

    replacements {
        string(current.parsed >= "26.4") {
            replace("Commands.LEVEL_GAMEMASTERS",
                    "net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS")
            replace("com.mojang.brigadier.arguments.StringArgumentType",
                    "net.minecraft.commands.arguments.StringArgument")
            replace("StringArgumentType", "StringArgument")
        }
    }
}

tasks.register("chiseledBuild") {
    group = "build"
    description = "Builds jars for every supported Minecraft version."
    dependsOn(stonecutter.tasks.named("build").map { it.values })
}

tasks.register("runClient") {
    group = "fabric"
    description = "Runs the Minecraft client for 26.3"
    dependsOn(":26.3:runClient")
}

tasks.register("runServer") {
    group = "fabric"
    description = "Runs the Minecraft server for 26.3"
    dependsOn(":26.3:runServer")
}
