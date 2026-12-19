package dev.deftu.minebench.run

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.platform.Platform
import java.io.File

object OptionsBackup {
    private fun files(gameDir: File) = File(gameDir, "options.txt") to File(gameDir, "minebench/options-backup.txt")

    fun write() {
        val (options, backup) = files(Platform.gameDirectory)
        if (!options.exists()) return
        backup.parentFile.mkdirs()
        options.copyTo(backup, overwrite = true)
    }

    fun clear() {
        files(Platform.gameDirectory).second.delete()
    }

    fun restoreAfterCrash(gameDir: File) {
        val (options, backup) = files(gameDir)
        if (!backup.exists()) return
        val _ = runCatching {
            backup.copyTo(options, overwrite = true)
            backup.delete()
            MineBench.LOGGER.warn("MineBench put back the options it changed before the game last closed unexpectedly")
        }
    }
}
