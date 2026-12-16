package dev.deftu.minebench.control

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.api.BenchmarkControl
import dev.deftu.minebench.api.RunRequest
import dev.deftu.minebench.platform.Platform
import dev.deftu.minebench.run.BenchmarkSession
import dev.deftu.minebench.run.RunOptions
import dev.deftu.minebench.screen.MainScreen
import dev.deftu.minebench.suite.Suites

object ApiControl : BenchmarkControl {
    override fun start(suiteId: String, request: RunRequest): String? {
        MineBench.ensureSuites()
        val suite = Suites[suiteId] ?: return "No suite called $suiteId."
        val options = RunOptions(
            preset = request.preset,
            repeats = request.repeats,
            warmUpSeconds = request.warmUpSeconds,
            measureSeconds = request.measureSeconds,
            cases = request.cases,
        )
        return BenchmarkSession.start(suite, options)
    }

    override fun cancel() {
        BenchmarkSession.cancel("Stopped by a mod.")
    }

    override fun openScreen() {
        Platform.setScreen(MainScreen(Platform.screen))
    }
}
