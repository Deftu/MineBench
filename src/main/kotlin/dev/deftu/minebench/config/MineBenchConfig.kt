package dev.deftu.minebench.config

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.core.Json
import dev.deftu.minebench.platform.Platform
import java.io.File

object MineBenchConfig {
    private val file: File
        get() = File(Platform.gameDirectory, "config/minebench.json")

    private var loaded = false

    private var button = false

    @JvmStatic
    var optionsButton: Boolean
        get() {
            load()
            return button
        }
        set(value) {
            load()
            button = value
            save()
        }

    private fun load() {
        if (loaded) return
        loaded = true
        if (!file.exists()) return
        runCatching {
            val values = Json.parse(file.readText()) as? Map<*, *> ?: return
            button = values["optionsButton"] as? Boolean ?: false
        }.onFailure { MineBench.LOGGER.error("Couldn't read the MineBench config", it) }
    }

    private fun save() {
        runCatching {
            file.parentFile.mkdirs()
            file.writeText(Json.write(linkedMapOf("optionsButton" to button)))
        }.onFailure { MineBench.LOGGER.error("Couldn't save the MineBench config", it) }
    }
}
