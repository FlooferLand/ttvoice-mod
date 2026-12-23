pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.parchmentmc.org") { name = "ParchmentMC" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    // Check the latest version on https://stonecutter.kikugie.dev/blog/
    id("dev.kikugie.stonecutter") version "0.10.1"

    // Used for cross-compat for 26.1+ and older versions (https://codeberg.org/KikuGie/loom-back-compat)
    id("dev.kikugie.loom-back-compat") version "0.4.4"

    // Sometimes it is needed to make Gradle run at all, so it doesn't hurt to have
    // (https://github.com/gradle/foojay-toolchains)
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        vcsVersion = "1.20.1-fabric"

        fun mc(mcVersion: String, loaders: Array<String>, name: String = mcVersion) =
            loaders.forEach { loader ->
                if (loader.contains("forge")) return@forEach  // TEMP
                version("$name-$loader", mcVersion)
            }

        mc("1.20.1", arrayOf("fabric"))
        mc("1.20.4", arrayOf("fabric", "neoforge"))
        mc("1.21.1", arrayOf("fabric", "neoforge"))
        mc("1.21.11", arrayOf("fabric", "neoforge"))
        mc("26.1", arrayOf("fabric", "neoforge"))
        mc("26.2", arrayOf("fabric", "neoforge"))
        mc("26.3", arrayOf("fabric", "neoforge"))
        mc("26.4", arrayOf("fabric", "neoforge"))
    }
}