package dev.deftu.minebench

import dev.deftu.minebench.core.RuleSet
import dev.deftu.minebench.run.BundledWorld
import dev.deftu.minebench.suite.Suites
import net.fabricmc.loader.api.FabricLoader
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object MineBench {
    const val ID = "minebench"
    const val NAME = "MineBench"

    val VERSION: String = FabricLoader.getInstance().getModContainer(ID).orElseThrow().metadata.version.friendlyString

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(NAME)

    //? if >=1.21.11 {
    val ruleSet = RuleSet.SNAKE_CASE
    //?} else if >=1.21 {
    /*val ruleSet = RuleSet.CAMEL_CASE
    *///?} else {
    /*val ruleSet = RuleSet.LEGACY
    *///?}

    private var suitesLoaded = false

    fun ensureSuites() {
        if (suitesLoaded) return
        suitesLoaded = true
        val scenes = if (BundledWorld.available) runCatching { BundledWorld.scenes() }.onFailure { LOGGER.error("Couldn't read the bundled scene file", it) }.getOrNull() else null
        Suites.load(scenes)
    }
}
