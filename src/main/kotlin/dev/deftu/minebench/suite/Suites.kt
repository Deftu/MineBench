package dev.deftu.minebench.suite

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.api.Availability
import dev.deftu.minebench.api.BenchmarkCase
import dev.deftu.minebench.api.BenchmarkListener
import dev.deftu.minebench.api.BenchmarkSuite
import dev.deftu.minebench.api.MineBenchEntrypoint
import dev.deftu.minebench.api.Scene
import dev.deftu.minebench.api.SceneMode
import dev.deftu.minebench.api.SuiteRegistry
import dev.deftu.minebench.api.SystemInfoSource
import net.fabricmc.loader.api.FabricLoader

object Suites {
    const val DEFAULT_ID = "minebench:default"

    private val registered = LinkedHashMap<String, BenchmarkSuite>()
    private val owners = HashMap<String, String>()
    private val infoSources = ArrayList<Pair<String, SystemInfoSource>>()

    val listeners = ArrayList<Pair<String, BenchmarkListener>>()

    var all: List<BenchmarkSuite> = emptyList()
        private set

    operator fun get(id: String): BenchmarkSuite? = registered[id]

    fun owner(id: String): String? = owners[id]

    fun load(scenes: SceneLibrary?) {
        registered.clear()
        listeners.clear()
        infoSources.clear()
        all = emptyList()
        if (scenes != null) add(builtIn(scenes), MineBench.ID)
        if (scenes != null && FabricLoader.getInstance().isDevelopmentEnvironment) SelfTest.registerSuites(registry(MineBench.ID), scenes)
        for (container in FabricLoader.getInstance().getEntrypointContainers("minebench", MineBenchEntrypoint::class.java)) {
            val modId = container.provider.metadata.id
            try {
                container.entrypoint.registerSuites(registry(modId))
            } catch (error: Throwable) {
                MineBench.LOGGER.error("{} failed to register its MineBench suites", modId, error)
            }
        }
    }

    private fun registry(modId: String) = object : SuiteRegistry {
        override fun register(suite: BenchmarkSuite) = add(suite, modId)

        override fun addListener(listener: BenchmarkListener) {
            listeners += modId to listener
        }

        override fun addSystemInfo(source: SystemInfoSource) {
            infoSources += modId to source
        }
    }

    fun modInfo(): Map<String, Map<String, String>> {
        val out = LinkedHashMap<String, Map<String, String>>()
        for ((modId, source) in infoSources) {
            runCatching { source.collect() }
                .onSuccess { out[modId] = out[modId].orEmpty() + it }
                .onFailure { MineBench.LOGGER.error("{} failed to report its system info", modId, it) }
        }
        return out
    }

    fun availability(case: BenchmarkCase): Availability {
        val loader = FabricLoader.getInstance()
        val missing = case.requiredMods.filterNot { loader.isModLoaded(it) }
        if (missing.isNotEmpty()) return Availability.unavailable("Needs ${missing.joinToString()}, which isn't installed")
        return runCatching { case.availability() }.getOrElse { Availability.unavailable("The availability check failed: ${it.message}") }
    }

    private fun add(suite: BenchmarkSuite, modId: String) {
        if (suite.id in registered) {
            MineBench.LOGGER.error("{} tried to register the suite {}, which {} already registered", modId, suite.id, owners[suite.id])
            return
        }
        registered[suite.id] = suite
        owners[suite.id] = modId
        all = registered.values.toList()
    }

    private fun builtIn(scenes: SceneLibrary): BenchmarkSuite {
        val builder = BenchmarkSuite.builder(DEFAULT_ID, "MineBench")
            .description("Flight over varied terrain, a busy still view and an empty sky.")
        for (path in scenes.paths) {
            builder.addCase(BenchmarkCase.builder("flight-${path.id}", "Flight: ${path.name}").scene(Scene.flight(path.id)).build())
        }
        builder.addCase(BenchmarkCase.builder("static", "Static terrain").scene(Scene.staticTerrain()).build())
        builder.addCase(BenchmarkCase.builder("sky", "Sky").scene(Scene.sky()).build())
        return builder.build()
    }

    fun modeId(scene: Scene): String = when (scene.mode) {
        SceneMode.FLIGHT -> "flight"
        SceneMode.STATIC_TERRAIN -> "static"
        SceneMode.SKY -> "sky"
        SceneMode.FIXED -> "fixed"
    }
}
