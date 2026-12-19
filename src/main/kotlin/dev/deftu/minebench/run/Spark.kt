package dev.deftu.minebench.run

import dev.deftu.minebench.api.MetricKind
import net.fabricmc.loader.api.FabricLoader

object Spark {
    private const val CPU_PROCESS = "spark.cpu_process"
    private const val CPU_SYSTEM = "spark.cpu_system"
    private const val MSPT = "spark.mspt"

    val available: Boolean by lazy { FabricLoader.getInstance().isModLoaded("spark") }

    fun declare(metrics: CaseMetrics) {
        if (!available) return
        metrics.declare(CPU_PROCESS, "Process CPU", "%", MetricKind.PER_RUN)
        metrics.declare(CPU_SYSTEM, "System CPU", "%", MetricKind.PER_RUN)
        metrics.declare(MSPT, "Server tick", "ms", MetricKind.PER_RUN)
    }

    fun record(metrics: CaseMetrics) {
        if (!available) return
        val _ = runCatching { SparkStats.record(metrics, CPU_PROCESS, CPU_SYSTEM, MSPT) }
    }
}
