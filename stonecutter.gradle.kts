stonecutter active "26.3" /* [SC] DO NOT EDIT */

stonecutter parameters {
    properties {
        tags(current.version)
    }
}

tasks.register("chiseledBuild") {
    group = "build"
    description = "Builds plugin jars for every supported Paper version."
    dependsOn(stonecutter.tasks.named("build").map { it.values })
}
