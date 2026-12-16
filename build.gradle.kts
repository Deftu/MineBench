import net.ornithemc.ploceus.api.PloceusGradleExtensionApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("dev.kikugie.loom-back-compat")
    id("org.jetbrains.kotlin.jvm")
    id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT" apply false
    id("ploceus") version "1.17.4" apply false
    id("dev.deftu.gradle.bloom") version "0.2.0"
    id("me.modmuss50.mod-publish-plugin") version "2.2.0"
}

val isOrnithe = stonecutter.current.version == "1.8.9"
val ploceus = if (isOrnithe) {
    pluginManager.apply("net.fabricmc.fabric-loom-remap")
    pluginManager.apply("ploceus")

    extensions.getByType<PloceusGradleExtensionApi>().apply {
        setIntermediaryGeneration(2)
    }
} else {
    null
}

val modid: String = sc.properties["mod.id"]
val modname: String = sc.properties["mod.name"]
val modgroup: String = sc.properties["mod.group"]
val modversion: String = sc.properties["mod.version"]
val moddescription: String = sc.properties["mod.description"]
val mcversion: String = sc.current.version
val mcDependencyVersion: String = sc.properties.getOrNull<String>("deps.minecraft") ?: mcversion
val versionrange: String = sc.properties["mod.mc_compat"]
val loaderversion: String = sc.properties["deps.fabric_loader"]
val flkversion: String = sc.properties["deps.fabric_language_kotlin"]
val flkminimum: String = sc.properties["deps.fabric_language_kotlin_min"]
val loader = if (isOrnithe) "ornithe" else "fabric"
val compatibleVersions: List<String> = sc.properties.rawOrNull("mod", "mc_releases")
    ?.asList().orEmpty().map { it.toString() }

version = "$modversion+$mcversion"
group = modgroup
base.archivesName = modid

val requiredJava: JavaVersion = when {
    isOrnithe || sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

repositories {
    fun strictMaven(url: String, alias: String, vararg groups: String) = exclusiveContent {
        forRepository { maven(url) { name = alias } }
        filter { groups.forEach(::includeGroup) }
    }

    mavenCentral()
    strictMaven("https://maven.fabricmc.net/", "FabricMC", "net.fabricmc")
    strictMaven("https://repo.lucko.me/", "Lucko", "me.lucko")
}

evaluationDependsOn(":api")
val api: Project = project(":api")

dependencies {
    minecraft("com.mojang:minecraft:$mcDependencyVersion")
    if (isOrnithe) {
        mappings(ploceus!!.layeredMappings {
            mappings("net.ornithemc:feather-gen2:$mcversion+build.${sc.properties["feather_build"] as String}:v2") {
                containsUnpick()
            }
        })
    } else {
        loomx.applyMojangMappings()
    }

    modImplementation("net.fabricmc:fabric-loader:$loaderversion")
    modImplementation("net.fabricmc:fabric-language-kotlin:$flkversion")
    implementation(api)
    compileOnly("me.lucko:spark-api:0.1-SNAPSHOT")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = rootProject.file("run")
        jvmArguments.add("-Dmixin.debug.export=true")
    }

    runConfigs.remove(runConfigs["server"])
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

val kotlinJvmTarget = JvmTarget.fromTarget(requiredJava.majorVersion)

tasks.withType<JavaCompile>().configureEach {
    options.release = requiredJava.majorVersion.toInt()
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions.jvmTarget = kotlinJvmTarget
}

bloom {
    replacement("@MOD_ID@", modid)
    replacement("@MOD_NAME@", modname)
    replacement("@MOD_VERSION@", modversion)
}

val worldVariant = when {
    isOrnithe -> "legacy"
    stonecutter.eval(mcversion, ">=26.2") -> "26.2"
    stonecutter.eval(mcversion, ">=26.1") -> "26.1"
    else -> "1.21"
}

tasks {
    processResources {
        val props = mapOf(
            "mod_id" to modid,
            "mod_name" to modname,
            "mod_version" to modversion,
            "mod_description" to moddescription,
            "minecraft_version_range" to versionrange,
            "loader_version" to loaderversion,
            "flk_version" to flkminimum,
            "java_version" to requiredJava.majorVersion,
        )

        inputs.properties(props)
        inputs.property("worldVariant", worldVariant)

        filesMatching("fabric.mod.json") { expand(props) }

        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        inputs.property("mixinJava", mixinJava)
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }

        val keep = setOf("$worldVariant.zip", if (isOrnithe) "legacy.json" else "modern.json")
        exclude { element ->
            val path = element.relativePath.pathString
            path.startsWith("assets/minebench/worlds/") && path.removePrefix("assets/minebench/worlds/") !in keep
        }
    }

    jar {
        inputs.property("archivesName", base.archivesName)

        from(rootProject.file("LICENSE.md")) {
            rename { "${it}_${inputs.properties["archivesName"]}" }
        }

        val apiJar = api.tasks.named<Jar>("jar")
        dependsOn(apiJar)
        from(apiJar.map { zipTree(it.archiveFile) }) {
            exclude("META-INF/MANIFEST.MF")
        }
    }

    register<Copy>("buildAndCollect") {
        group = "build"
        description = "Builds mod jars and copies results to `build/libs/{mod version}/`"

        inputs.property("version", modversion)
        from(loomx.modJar.flatMap { it.archiveFile }, loomx.modSourcesJar.flatMap { it.archiveFile })
        into(rootProject.layout.buildDirectory.file("libs/$modversion"))
    }
}

val modrinthId = listOf("oneconfig.publish.modrinth", "publish.modrinth")
    .firstNotNullOfOrNull { findProperty(it) }?.toString()?.takeIf { it.isNotBlank() }
val modrinthToken = listOf("oneconfig.publish.modrinth.token", "publish.modrinth.token", "modrinth.token")
    .firstNotNullOfOrNull { findProperty(it) }?.toString()?.takeIf { it.isNotBlank() }
val curseforgeId = listOf("oneconfig.publish.curseforge", "publish.curseforge")
    .firstNotNullOfOrNull { findProperty(it) }?.toString()?.takeIf { it.isNotBlank() }
val curseforgeToken = listOf("oneconfig.publish.curseforge.token", "publish.curseforge.token", "curseforge.token")
    .firstNotNullOfOrNull { findProperty(it) }?.toString()?.takeIf { it.isNotBlank() }

val changelogFile = rootProject.file("CHANGELOG.md")

fun currentChangelogSection(): String? {
    if (!changelogFile.exists()) return null
    val headingPattern = Regex("^##\\s+\\[?v?" + Regex.escape(modversion) + "]?(\\s.*)?$")
    val lines = changelogFile.readLines()
    val start = lines.indexOfFirst { headingPattern.matches(it.trimEnd()) }
    if (start < 0) return null
    val end = (start + 1 until lines.size).firstOrNull { lines[it].startsWith("## ") } ?: lines.size
    val section = lines.subList(start + 1, end)
    if (section.none { it.isNotBlank() && !it.trimStart().startsWith("#") }) return null
    return section.joinToString("\n").trim()
}

fun missingChangelog() = GradleException("Changelog for version $modversion not found. Add a non-empty `## [$modversion] - YYYY-MM-DD` section to CHANGELOG.md.")

val validateChangelog = tasks.register("validateChangelog") {
    description = "Validates that CHANGELOG.md has a non-empty section for the current version."
    doLast {
        val section = currentChangelogSection() ?: throw missingChangelog()
        logger.lifecycle("Changelog for $modversion:\n$section")
    }
}

tasks.matching { it.name == "publishMods" || it.name == "publishModrinth" || it.name == "publishCurseforge" }.configureEach {
    dependsOn(validateChangelog)
}

publishMods {
    file = loomx.modJar.flatMap { it.archiveFile }

    displayName = modversion
    version = "v$modversion"
    changelog = providers.provider { currentChangelogSection() ?: throw missingChangelog() }
    type = when {
        "beta" in modversion.lowercase() -> BETA
        "alpha" in modversion.lowercase() -> ALPHA
        else -> STABLE
    }

    modLoaders.add(loader)

    dryRun = modrinthId == null || modrinthToken == null || (curseforgeId != null && curseforgeToken == null)

    if (modrinthId != null) {
        modrinth {
            projectId = modrinthId
            accessToken = modrinthToken.orEmpty()

            minecraftVersions.addAll(compatibleVersions.ifEmpty { listOf(mcversion) })

            requires("fabric-language-kotlin")
        }
    }

    if (curseforgeId != null && !isOrnithe) {
        curseforge {
            projectId = curseforgeId
            accessToken = curseforgeToken.orEmpty()

            minecraftVersions.addAll(compatibleVersions.ifEmpty { listOf(mcversion) })
            client = true

            requires("fabric-language-kotlin")
        }
    }
}

if (curseforgeId != null && isOrnithe) tasks.register("publishCurseforge")
