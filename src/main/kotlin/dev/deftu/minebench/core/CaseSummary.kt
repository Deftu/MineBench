package dev.deftu.minebench.core

class CaseSummary(
    val averageFps: Spread,
    val low1Fps: Double,
    val low01Fps: Double,
    val p50Ms: Double,
    val p95Ms: Double,
    val p99Ms: Double,
    val gpuMs: Double?,
    val heapPeakMb: Double,
    val vramUsedMb: Double?,
    val metrics: Map<String, Double>,
) {
    val unstable: Boolean
        get() = averageFps.relative > Statistics.SPREAD_LIMIT

    companion object {
        fun of(runs: List<RunResult>): CaseSummary? {
            if (runs.isEmpty()) return null
            fun med(pick: (RunResult) -> Double) = Statistics.median(runs.map(pick))
            val gpu = runs.mapNotNull { it.gpuMs?.mean }
            val vram = runs.mapNotNull { it.memory.vramUsedMb }
            val metricIds = runs.flatMap { run -> run.metrics.map { it.id } }.distinct()
            return CaseSummary(
                averageFps = Statistics.spread(runs.map { it.frames.averageFps }),
                low1Fps = med { it.frames.low1Fps },
                low01Fps = med { it.frames.low01Fps },
                p50Ms = med { it.frames.p50Ms },
                p95Ms = med { it.frames.p95Ms },
                p99Ms = med { it.frames.p99Ms },
                gpuMs = if (gpu.isEmpty()) null else Statistics.median(gpu),
                heapPeakMb = med { it.memory.heapPeakMb },
                vramUsedMb = if (vram.isEmpty()) null else Statistics.median(vram),
                metrics = metricIds.associateWith { id -> Statistics.median(runs.mapNotNull { run -> run.metrics.firstOrNull { it.id == id }?.headline }) },
            )
        }
    }
}
