plugins {
    id("net.fabricmc.fabric-loom") version "1.20.2"
    id("maven-publish")
    id("dev.kikugie.stonecutter")
}

version = "${property("version")}+${stonecutter.current.version}"
group = property("maven_group").toString()

base {
    archivesName.set(property("archives_base_name").toString())
}

repositories {
    mavenCentral()
    maven("https://maven.terraformersmc.com/releases/") {
        name = "Terraformers"
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${stonecutter.current.version}")
    implementation("net.fabricmc:fabric-loader:${property("loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_version")}")
    implementation("com.terraformersmc:modmenu:${property("modmenu_version")}")
}

tasks.processResources {
    val loaderVersion = project.property("loader_version").toString()
    val modVersion = project.version.toString()
    val minecraftVersionRange = when (stonecutter.current.version) {
        "26.1.2" -> ">=26.1 <26.2"
        "26.2" -> ">=26.2 <26.3"
        "26.3" -> ">=26.3 <26.4"
        "26.4" -> ">=26.4"
        else -> stonecutter.current.version
    }

    exclude("META-INF/neoforge.mods.toml")
    exclude("pack.mcmeta")

    inputs.property("minecraft_version", minecraftVersionRange)
    inputs.property("loader_version", loaderVersion)
    inputs.property("version", modVersion)

    filesMatching("fabric.mod.json") {
        expand(
            "minecraft_version" to minecraftVersionRange,
            "version" to modVersion,
            "loader_version" to loaderVersion
        )
    }
}

val targetJavaVersion = 25
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(targetJavaVersion)
}

java {
    withSourcesJar()
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(targetJavaVersion))
    }
}

tasks.jar {
    from("LICENSE") {
        rename { "${it}_${property("archives_base_name")}" }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
}

loom {
    runConfigs.configureEach {
        runDir = "../../run"
    }
}

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    dependsOn(tasks.named("jar"))
    from(tasks.named("jar").flatMap { (it as Jar).archiveFile })
    into(rootProject.layout.buildDirectory.dir("chiseled-jars"))
    rename { originalName ->
        val baseName = originalName.substringBeforeLast(".jar")
        "${baseName}-fabric.jar"
    }
}
