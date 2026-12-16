plugins {
    id("net.neoforged.moddev") version "2.0.150"
    id("maven-publish")
    id("dev.kikugie.stonecutter")
}

version = "${property("version")}+${stonecutter.current.version}"
group = property("maven_group").toString()

base {
    archivesName.set(property("archives_base_name").toString())
}

val targetJavaVersion = 25
java {
    withSourcesJar()
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(targetJavaVersion))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(targetJavaVersion)
}

neoForge {
    version = property("neoforge_version").toString()

    runs {
        create("client") {
            client()
            gameDirectory = rootProject.file("run")
        }
    }

    mods {
        create("duperautowalk") {
            sourceSet(sourceSets.main.get())
        }
    }
}

tasks.processResources {
    val neoforgeRange = project.property("neoforge_range").toString()
    val modVersion = project.version.toString()
    val mcVersionRange = when (stonecutter.current.version) {
        "26.1.2" -> "[26.1,26.2)"
        "26.2" -> "[26.2,26.3)"
        "26.3" -> "[26.3,26.4)"
        "26.4" -> "[26.4,)"
        else -> stonecutter.current.version
    }

    exclude("fabric.mod.json")

    inputs.property("modVersion", modVersion)
    inputs.property("neoforgeRange", neoforgeRange)
    inputs.property("mcVersionRange", mcVersionRange)

    filesMatching("META-INF/neoforge.mods.toml") {
        expand(
            "modVersion" to modVersion,
            "neoforgeRange" to neoforgeRange,
            "mcVersionRange" to mcVersionRange
        )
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

tasks.register<Copy>("buildAndCollect") {
    group = "build"
    dependsOn(tasks.named("jar"))
    from(tasks.named("jar").flatMap { (it as Jar).archiveFile })
    into(rootProject.layout.buildDirectory.dir("chiseled-jars"))
    rename { originalName ->
        val baseName = originalName.substringBeforeLast(".jar")
        "${baseName}-neoforge.jar"
    }
}
