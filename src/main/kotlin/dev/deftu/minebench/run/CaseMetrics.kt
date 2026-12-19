package dev.deftu.minebench.run

import dev.deftu.minebench.api.FrameTimer
import dev.deftu.minebench.api.Metric
import dev.deftu.minebench.api.MetricDirection
import dev.deftu.minebench.api.MetricKind
import dev.deftu.minebench.api.MetricSpec
import dev.deftu.minebench.core.MetricInfo
import dev.deftu.minebench.core.MetricValue

class CaseMetrics {
    private val metrics = LinkedHashMap<String, CustomMetric>()
    private val timersById = HashMap<String, CaseTimer>()
    val timers = ArrayList<CaseTimer>()

    fun declare(id: String, name: String, unit: String, kind: MetricKind): Metric =
        declare(MetricInfo(id, name, unit, kind))

    fun declare(spec: MetricSpec): Metric =
        declare(MetricInfo(spec.id, spec.name, spec.unit, spec.kind, spec.direction, spec.decimals))

    private fun declare(info: MetricInfo): CustomMetric = metrics.getOrPut(info.id) { CustomMetric(info) }

    fun cpuTimer(id: String, name: String): FrameTimer = timer(id, name) { CpuFrameTimer(it) }

    fun gpuTimer(id: String, name: String): FrameTimer = timer(id, name) { GpuFrameTimer(it) }

    private fun timer(id: String, name: String, create: (SampleBuffer) -> CaseTimer): FrameTimer = timersById.getOrPut(id) {
        val metric = declare(MetricInfo(id, name, "ms", MetricKind.PER_FRAME, MetricDirection.LOWER_IS_BETTER, 3))
        create(checkNotNull(metric.samples)).also { timers += it }
    }

    operator fun get(id: String): Metric? = metrics[id]

    val infos: List<MetricInfo>
        get() = metrics.values.map { it.info }

    fun resetAll() {
        metrics.values.forEach { it.reset() }
        timers.forEach { it.discard() }
    }

    fun results(): List<MetricValue> = metrics.values.mapNotNull { it.result() }

    fun close() {
        timers.forEach { it.close() }
    }
}
