package dev.deftu.minebench.run

import dev.deftu.minebench.api.BenchmarkCase
import dev.deftu.minebench.core.RunTiming

class RunOptions(
    val preset: Boolean = false,
    val repeats: Int = 3,
    val warmUpSeconds: Double = 5.0,
    val measureSeconds: Double = 20.0,
    val cases: Set<String>? = null,
    val headless: Boolean = false,
) {
    fun timing(case: BenchmarkCase): RunTiming {
        val timing = case.timing
        return RunTiming(
            timing.warmUpSeconds ?: warmUpSeconds,
            timing.measureSeconds ?: measureSeconds,
            timing.repeats ?: repeats.coerceAtLeast(1),
        )
    }
}
