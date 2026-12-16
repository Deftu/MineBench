package dev.deftu.minebench.run

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.platform.Platform
import dev.deftu.minebench.suite.Suites

object Headless {
    private var handled = false

    @JvmStatic
    fun onTitleScreen() {
        if (handled) return
        handled = true
        val request = System.getProperty("minebench.run")?.takeIf { it.isNotBlank() } ?: return
        MineBench.ensureSuites()
        val whole = Suites[request] != null || request == "default"
        val suiteId = if (whole) request else request.substringBeforeLast(':')
        val cases = if (whole) null else request.substringAfterLast(':', "").split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet().ifEmpty { null }
        val suite = Suites[suiteId] ?: Suites[Suites.DEFAULT_ID].takeIf { suiteId == "default" }
        if (suite == null) {
            MineBench.LOGGER.error("No MineBench suite called {}; known suites: {}", suiteId, Suites.all.joinToString { it.id })
            Platform.quit()
            return
        }
        val options = RunOptions(
            preset = System.getProperty("minebench.settings") == "preset",
            repeats = System.getProperty("minebench.repeats")?.toIntOrNull() ?: 3,
            warmUpSeconds = System.getProperty("minebench.warmup")?.toDoubleOrNull() ?: 5.0,
            measureSeconds = System.getProperty("minebench.measure")?.toDoubleOrNull() ?: 20.0,
            cases = cases,
            headless = true,
        )
        val error = BenchmarkSession.start(suite, options)
        if (error != null) {
            MineBench.LOGGER.error("MineBench couldn't start: {}", error)
            Platform.quit()
        }
    }
}
