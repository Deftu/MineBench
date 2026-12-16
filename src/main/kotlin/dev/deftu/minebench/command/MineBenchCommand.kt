package dev.deftu.minebench.command

import dev.deftu.minebench.platform.Platform
import dev.deftu.minebench.screen.MainScreen

object MineBenchCommand {
    const val NAME = "minebench"

    @Volatile
    private var pending = false

    @JvmStatic
    fun run(command: String): Boolean {
        if (!command.removePrefix("/").trim().equals(NAME, ignoreCase = true)) return false
        pending = true
        return true
    }

    @JvmStatic
    fun onFrameStart() {
        if (!pending) return
        pending = false
        Platform.setScreen(MainScreen(null))
    }
}
