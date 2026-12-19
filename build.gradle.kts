plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    fabricApi = false
    modJson {
        property("flk_version", prop("deps.fabric_language_kotlin"))
    }
}

repositories {
    exclusiveContent {
        forRepository { maven("https://repo.lucko.me/") { name = "Lucko" } }
        filter { includeGroup("me.lucko") }
    }
}

evaluationDependsOn(":api")
val apiJar = project(":api").tasks.named<Jar>("jar")

dependencies {
    modImplementation("net.fabricmc:fabric-language-kotlin:${polyfrost.prop("deps.fabric_language_kotlin")}")
    implementation(project(":api"))
    compileOnly("me.lucko:spark-api:0.1-SNAPSHOT")
}

val legacy = sc.current.parsed < "1.21"
val worldVariant = when {
    legacy -> "legacy"
    sc.current.parsed >= "26.2" -> "26.2"
    sc.current.parsed >= "26.1" -> "26.1"
    else -> "1.21"
}

tasks.processResources {
    inputs.property("worldVariant", worldVariant)
    val worlds = "assets/minebench/worlds/"
    val keep = setOf("$worldVariant.zip", if (legacy) "legacy.json" else "modern.json")
    exclude {
        val path = it.relativePath.pathString
        path.startsWith(worlds) && path.removePrefix(worlds) !in keep
    }
}

tasks.jar {
    from(apiJar.map { zipTree(it.archiveFile) }) {
        exclude("META-INF/MANIFEST.MF")
    }
}
