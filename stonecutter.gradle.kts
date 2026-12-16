plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.4-fabric"

stonecutter parameters {
    constants.match(current.project.substringAfterLast('-'), "fabric", "neoforge")
}

tasks.register("chiseledBuildAndCollect") {
    group = "project"
    dependsOn(
        ":26.1.2-fabric:buildAndCollect",
        ":26.1.2-neoforge:buildAndCollect",
        ":26.2-fabric:buildAndCollect",
        ":26.2-neoforge:buildAndCollect",
        ":26.3-fabric:buildAndCollect",
        ":26.3-neoforge:buildAndCollect",
        ":26.4-fabric:buildAndCollect",
        ":26.4-neoforge:buildAndCollect"
    )
}
