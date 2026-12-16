package dev.deftu.minebench.core

import kotlin.math.ceil
import kotlin.math.floor

object Statistics {
    const val SPREAD_LIMIT = 0.05

    fun frames(frameNanos: IntArray, count: Int, durationNanos: Long): FrameStats {
        if (count <= 0 || durationNanos <= 0) return FrameStats.EMPTY
        val sorted = DoubleArray(count) { frameNanos[it] / 1_000_000.0 }
        sorted.sort()
        val seconds = durationNanos / 1e9
        return FrameStats(
            frames = count,
            durationSeconds = seconds,
            averageFps = count / seconds,
            low1Fps = fps(worstMean(sorted, 0.01)),
            low01Fps = fps(worstMean(sorted, 0.001)),
            meanMs = sorted.average(),
            p50Ms = percentile(sorted, 50.0),
            p90Ms = percentile(sorted, 90.0),
            p95Ms = percentile(sorted, 95.0),
            p99Ms = percentile(sorted, 99.0),
            p999Ms = percentile(sorted, 99.9),
            maxMs = sorted.last(),
        )
    }

    fun distribution(values: DoubleArray, count: Int): Distribution {
        if (count <= 0) return Distribution.EMPTY
        val sorted = values.copyOf(count)
        sorted.sort()
        return Distribution(count, sorted.average(), percentile(sorted, 50.0), percentile(sorted, 95.0), percentile(sorted, 99.0), sorted.last())
    }

    fun percentile(sorted: DoubleArray, percent: Double): Double {
        if (sorted.isEmpty()) return 0.0
        if (sorted.size == 1) return sorted[0]
        val rank = percent.coerceIn(0.0, 100.0) / 100.0 * (sorted.size - 1)
        val low = floor(rank).toInt()
        val high = ceil(rank).toInt()
        val fraction = rank - low
        return sorted[low] + (sorted[high] - sorted[low]) * fraction
    }

    fun worstMean(sorted: DoubleArray, share: Double): Double {
        if (sorted.isEmpty()) return 0.0
        val take = maxOf(1, ceil(sorted.size * share).toInt())
        var sum = 0.0
        for (i in sorted.size - take until sorted.size) sum += sorted[i]
        return sum / take
    }

    fun median(values: List<Double>): Double {
        if (values.isEmpty()) return 0.0
        val sorted = values.sorted()
        val middle = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[middle] else (sorted[middle - 1] + sorted[middle]) / 2
    }

    fun spread(values: List<Double>): Spread {
        if (values.isEmpty()) return Spread(0.0, 0.0, 0.0)
        return Spread(median(values), values.min(), values.max())
    }

    private fun fps(ms: Double): Double = if (ms <= 0.0) 0.0 else 1000.0 / ms
}
