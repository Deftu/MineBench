package dev.deftu.minebench.core

class Distribution(val count: Int, val mean: Double, val p50: Double, val p95: Double, val p99: Double, val max: Double) {
    companion object {
        val EMPTY = Distribution(0, 0.0, 0.0, 0.0, 0.0, 0.0)
    }
}
