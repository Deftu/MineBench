package dev.deftu.minebench.core

class MetricValue(val id: String, val perFrame: Distribution?, val perRun: Double?) {
    val headline: Double
        get() = perFrame?.mean ?: perRun ?: 0.0
}
