import org.gradle.kotlin.dsl.minecraft

// Based on Kiku's Stonecutter template thank you Kiku :3 :3
// https://github.com/stonecutter-versioning/stonecutter-template-fabric/blob/main/build.gradle.kts

val java = when {
    stonecutter.eval(stonecutter.current.version, ">=26.1") -> JavaVersion.VERSION_25
    stonecutter.eval(stonecutter.current.version, ">=1.20.5") -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}
val kotlinVersion = "2.3.10"
val loader = sc.current.project.split("-").last()
val isFabric = loader == "fabric"
val isNeoforge = loader == "neoforge"
val hasFigura = false // isFabric && sc.current.parsed <= property("latest_figura_mc_version")

stonecutter {
    constants["fabric"] = isFabric
    constants["neoforge"] = isNeoforge
    constants["has_figura"] = hasFigura
}

plugins {
    kotlin("jvm") version "2.3.10"
    id("com.google.devtools.ksp") version "2.3.5"
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin") version "1.1.0"
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"
base.archivesName = sc.properties["mod.id"]

val isAlpha = "alpha" in version.toString()
val isBeta = "beta" in version.toString()

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

// Used for publishing on Modrinth and Curseforge
val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
    ?.asList().orEmpty().map { it.toString() }

evaluationDependsOnChildren()

repositories {
    mavenCentral()

    // Simple Voice Chat
    maven("https://maven.maxhenkel.de/releases")
    maven {
        name = "Modrinth"
        url = uri("https://api.modrinth.com/maven")
        content { includeGroup("maven.modrinth") }
    }

    // Mod Menu
    maven("https://maven.nucleoid.xyz/") { name = "Nucleoid" }
    maven("https://maven.shedaniel.me/")
    maven("https://maven.terraformersmc.com/releases/")

    // Figura
    maven("https://maven.quiltmc.org/repository/release/")
    maven("https://maven.figuramc.org/releases") { name = "Figura Maven Release" }
    maven("https://maven.figuramc.org/snapshots") { name = "Figura Maven Snapshots" }
    maven("https://jitpack.io")

    // Dev Auth
    maven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1")
}

loom {
    splitEnvironmentSourceSets()
    mods {
        register("ttvoice") {
            sourceSet(sourceSets["client"])
        }
    }
    runs {
        configureEach {
            runDirectory.set(File("../../run")) // Shared run folder between versions

            val username = System.getProperty("username", "")
            if (username.isNotEmpty()) {
                programArguments.addAll(listOf("--username", username))
                jvmArguments.add("-Ddevauth.enabled=false")
                environmentVars.put("DEVAUTH_ENABLED", "false")
            } else {
                jvmArguments.add("-Ddevauth.enabled=true")
                environmentVars.put("DEVAUTH_ENABLED", "true")
            }
        }
    }
}

// I have to do this because Java and the jar format are so ancient they can't even list the files a jar contains
val generateNativesIndex = tasks.register("generateNativesIndex") {
    description = "Generates a file list because the JVM can't list files"

    val nativesDir = layout.projectDirectory.dir("../../src/client/resources/native")
    val outputFile = layout.buildDirectory.file("generated/resources/_natives_index.txt")

    inputs.dir(nativesDir)
    outputs.file(outputFile)

    doLast {
        val dir = nativesDir.asFile
        val outputFile = outputFile.get().asFile
        outputFile.parentFile.mkdirs()

        val files = fileTree(dir).matching { include("**/*") }.files
        outputFile.writeText(
            files.joinToString("\n") {
                dir.toPath().relativize(it.toPath()).toString().replace('\\', '/')
            }.trim()
        )
        println("Wrote ${files.size} files to index '${outputFile.path}'")
    }
}

sourceSets {
    named("client") {
        resources.srcDir(generateNativesIndex.map { it.outputs.files.singleFile.parentFile })
    }
}

fun dep(name: String): String = sc.properties.getOrNull("deps.${name}").orEmpty()
fun versionedDep(name: String): String = sc.properties.getOrNull("${sc.current.version}.deps.${name}").orEmpty()
dependencies {
    loomx.applyMojangMappings()

    minecraft("com.mojang:minecraft:${sc.current.version}")
    implementation("org.jetbrains.kotlin:kotlin-reflect:${kotlinVersion}")

    if (isFabric) {
        if (dep("fabric_language_kotlin").split("+")[1] != "kotlin.$kotlinVersion") {
            error("Fabric Language Kotlin and Kotlin version do not match up")
        }
        modImplementation("net.fabricmc:fabric-loader:${dep("fabric_loader")}")
        modImplementation("net.fabricmc.fabric-api:fabric-api:${versionedDep("fabric_api")}")
        modImplementation("net.fabricmc:fabric-language-kotlin:${dep("fabric_language_kotlin")}")
    } else if (isNeoforge) {
        modImplementation("net.neoforged:neoforge:${dep("neoforge")}")
    }

    // Config
    implementation("com.moandjiezana.toml:toml4j:${dep("toml4j")}")
    include("com.moandjiezana.toml:toml4j:${dep("toml4j")}")
    modApi("com.terraformersmc:modmenu:${versionedDep("mod_menu")}")

    // Simple voice chat
    modImplementation("de.maxhenkel.voicechat:voicechat-api:${versionedDep("simple_voice_chat_api")}")
    modImplementation("maven.modrinth:simple-voice-chat:$loader-${versionedDep("simple_voice_chat")}")

    // Figura integration
    if (hasFigura) {
        compileOnly("org.figuramc:figura-fabric:${dep("figura")}+${sc.current.version}")
    }
    compileOnly("com.github.FiguraMC.luaj:luaj-core:${dep("luaj")}")
    compileOnly("com.github.FiguraMC.luaj:luaj-jse:${dep("luaj")}")
    compileOnly("com.neovisionaries:nv-websocket-client:${dep("nv_websocket")}")
    annotationProcessor("io.github.llamalad7:mixinextras-$loader:${dep("mixin_extras")}")
    include("io.github.llamalad7:mixinextras-$loader:${dep("mixin_extras")}")

    // Outside dependencies
    modRuntimeOnly("me.djtheredstoner:DevAuth-$loader:${dep("dev_auth")}")
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8")
    implementation("net.java.dev.jna:jna-platform:${dep("jna")}")

    // Testing
    testImplementation("net.fabricmc:fabric-loader-junit:${dep("fabric_loader")}")
    testImplementation("io.kotest:kotest-runner-junit5:${dep("junit")}")
    testImplementation(kotlin("test"))
}

loom {
    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run") // Shares the run directory between versions
        jvmArguments.add("-Dmixin.debug.export=true") // Exports transformed classes for debugging
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

kotlin {
    jvmToolchain(java.majorVersion.toInt())
}

tasks {
    processResources {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        dependsOn(generateNativesIndex)
    }

    withType<Test>().configureEach {
        dependsOn(generateNativesIndex)
        useJUnitPlatform()
    }

    withType<ProcessResources>().configureEach {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        dependsOn(generateNativesIndex)

        fun MutableMap<String, String>.register(key: String, value: String) {
            inputs.property(key, value)
            set(key, value)
        }

        val fabricLanguageKotlin = "${dep("fabric_language_kotlin")}+kotlin.$kotlinVersion"
        val voiceChatMod = versionedDep("simple_voice_chat")
        val props = mapOf(
            "minecraft" to sc.properties["${sc.current.version}.mod.mc_compat"],
            "version" to version as String,
            "kotlin" to kotlinVersion,
            "java" to requiredJava.majorVersion,
            "fabric_loader" to Regex("\\d+\\.\\d+").find(sc.properties["deps.fabric_loader"])!!.value,
            "fabric_language_kotlin" to fabricLanguageKotlin,
            "voicechat_mod" to voiceChatMod,
            "mod_menu" to versionedDep("mod_menu"),
            "figura" to dep("figura"),
            "archivesName" to base.archivesName.get(),
            "archivesBaseName" to base.archivesName.get()
        )
        props.forEach() { (k, v) ->
            inputs.property(k, v)
        }

        exclude("**/*.lnk")
        filesMatching("fabric.mod.json") { expand(props) }

        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }
    }

    // Includes the license file in the built mod
    withType<Jar> {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        val name = sc.properties["mod.id"]
        inputs.property("mod_id", name)
        from("../../LICENSE") { rename { "$it-$name.txt" } }
        from("../../LICENSE_EXT") { rename { "$it-$name.txt" } }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", sc.properties["mod.version"])
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/${sc.properties["mod.version"]}"))
    }
}

publishMods {
    // Utils
    val modVersion = sc.properties["mod.version"]

    // Release
    displayName.set("$modVersion for ${compatibleVersions.joinToString(", ")}")
    file.set(loomx.modJar.get().archiveFile)
    changelog.set(
        rootProject.file("changelogs/$modVersion.md")
            .takeIf { it.exists() }
            ?.readText()
            ?: "No changelog provided."
    )
    type.set(
        when {
            isAlpha -> ALPHA
            isBeta -> BETA
            else -> STABLE
        }
    )
    modLoaders.add("fabric")
    // modLoaders.add("neoforge")
    // modLoaders.add("forge")

    // dryRun = true

    // Dependencies
    val requiredDeps = setOf("simple-voice-chat", "fabric-language-kotlin")
    val optionalDeps = setOf("modmenu", "figura")

    // NOTE: SVC's API does not work through Connector

    // Modrinth
    val modrinthId = property("mod.modrinthId") as String
    val modrinthToken = runCatching { System.getenv("tokens.modrinth") }
        .getOrElse { error("Modrinth publish token wasn't provided") }
    if (modrinthId.isNotBlank() && modrinthToken != null) {
        val common = modrinthOptions {
            projectId.set(modrinthId)
            accessToken.set(modrinthToken)
            minecraftVersions.addAll(compatibleVersions)
            requiredDeps.forEach { requires { slug = it } }
            optionalDeps.forEach { optional { slug = it } }
        }
        modrinth("modrinth_fabric") {
            from(common)
            requires { slug.set("fabric-api") }
        }
        /*modrinth("modrinth_neoforge") {
            from(common)
            requires { slug.set("connector") }
            requires { slug.set("forgified-fabric-api") }
        }*/
    }

    // Curseforge
    val curseforgeId = property("mod.curseforgeId") as String
    val curseforgeToken = runCatching { System.getenv("tokens.curseforge") }
        .getOrElse { error("Curseforge publish token wasn't provided") }
    if (curseforgeId.isNotBlank() && curseforgeToken != null) {
        val common = curseforgeOptions {
            projectId.set(curseforgeId)
            accessToken.set(curseforgeToken)
            minecraftVersions.addAll(compatibleVersions)
            requiredDeps.forEach { requires { slug = it } }
            optionalDeps.forEach { optional { slug = it } }
        }
        curseforge("curseforge_fabric") {
            from(common)
            requires { slug.set("fabric-api") }
        }
        /*curseforge("curseforge_neoforge") {
            from(common)
            requires { slug.set("connector") }
            requires { slug.set("forgified-fabric-api") }
        }*/
    }
}
