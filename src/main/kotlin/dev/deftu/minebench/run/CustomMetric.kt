package dev.deftu.minebench.run

import dev.deftu.minebench.api.Metric
import dev.deftu.minebench.api.MetricKind
import dev.deftu.minebench.core.MetricInfo
import dev.deftu.minebench.core.MetricValue
import dev.deftu.minebench.core.Statistics
import java.util.concurrent.atomic.AtomicLong

class CustomMetric(val info: MetricInfo) : Metric {
    val samples = if (info.kind == MetricKind.PER_FRAME) SampleBuffer() else null
    private val bits = AtomicLong(empty())

    override fun record(value: Double) {
        if (!BenchmarkSession.recording) return
        when {
            samples != null -> samples.add(value)
            info.kind == MetricKind.COUNTER -> {
                while (true) {
                    val old = bits.get()
                    if (bits.compareAndSet(old, (Double.fromBits(old) + value).toRawBits())) break
                }
            }
            else -> bits.set(value.toRawBits())
        }
    }

    fun reset() {
        samples?.reset()
        bits.set(empty())
    }

    fun result(): MetricValue? {
        if (samples != null) {
            if (samples.count == 0) return null
            return MetricValue(info.id, Statistics.distribution(samples.values, samples.count), null)
        }
        val value = Double.fromBits(bits.get())
        return if (value.isNaN()) null else MetricValue(info.id, null, value)
    }

    private fun empty(): Long = (if (info.kind == MetricKind.COUNTER) 0.0 else Double.NaN).toRawBits()
}
