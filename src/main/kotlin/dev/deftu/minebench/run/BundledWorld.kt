package dev.deftu.minebench.run

import dev.deftu.minebench.platform.Platform
import dev.deftu.minebench.suite.SceneLibrary
import java.io.File
import java.util.zip.ZipInputStream

object BundledWorld {
    const val FOLDER = "MineBench"

    //? if >=26.2 {
    private const val WORLD = "/assets/minebench/worlds/26.2.zip"
    //?} else if >=26.1 {
    /*private const val WORLD = "/assets/minebench/worlds/26.1.zip"
    *///?} else if >=1.21 {
    /*private const val WORLD = "/assets/minebench/worlds/1.21.zip"
    *///?} else {
    /*private const val WORLD = "/assets/minebench/worlds/legacy.zip"
    *///?}

    //? if >=1.21 {
    private const val SCENE = "/assets/minebench/worlds/modern.json"
    //?} else {
    /*private const val SCENE = "/assets/minebench/worlds/legacy.json"
    *///?}

    val available: Boolean = javaClass.getResource(WORLD) != null

    fun scenes(): SceneLibrary {
        val text = javaClass.getResourceAsStream(SCENE)?.use { it.reader().readText() }
            ?: throw IllegalStateException("MineBench is missing its scene file")
        return SceneLibrary.parse(text)
    }

    fun install() {
        val target = File(Platform.gameDirectory, "saves/$FOLDER")
        if (target.exists()) target.deleteRecursively()
        target.mkdirs()
        val stream = javaClass.getResourceAsStream(WORLD) ?: throw IllegalStateException("MineBench is missing its world")
        ZipInputStream(stream.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val out = File(target, entry.name).canonicalFile
                if (!out.path.startsWith(target.canonicalPath)) throw IllegalStateException("Bad path in the bundled world: ${entry.name}")
                if (entry.isDirectory) {
                    out.mkdirs()
                } else {
                    out.parentFile.mkdirs()
                    out.outputStream().use { zip.copyTo(it) }
                }
            }
        }
    }
}
