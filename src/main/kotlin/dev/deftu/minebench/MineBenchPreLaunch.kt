package dev.deftu.minebench

import dev.deftu.minebench.api.BenchmarkControl
import dev.deftu.minebench.control.ApiControl
import dev.deftu.minebench.run.OptionsBackup
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint

object MineBenchPreLaunch : PreLaunchEntrypoint {
    override fun onPreLaunch() {
        OptionsBackup.restoreAfterCrash(FabricLoader.getInstance().gameDir.toFile())
        BenchmarkControl.install(ApiControl)
    }
}
