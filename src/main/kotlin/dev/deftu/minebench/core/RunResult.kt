package dev.deftu.minebench.core

class RunResult(
    val repeat: Int,
    val frames: FrameStats,
    val gpuMs: Distribution?,
    val memory: MemoryStats,
    val metrics: List<MetricValue>,
    val warnings: Set<Warning>,
)
