package dev.deftu.minebench.core

class FrameStats(
    val frames: Int,
    val durationSeconds: Double,
    val averageFps: Double,
    val low1Fps: Double,
    val low01Fps: Double,
    val meanMs: Double,
    val p50Ms: Double,
    val p90Ms: Double,
    val p95Ms: Double,
    val p99Ms: Double,
    val p999Ms: Double,
    val maxMs: Double,
) {
    companion object {
        val EMPTY = FrameStats(0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
    }
}
