package dev.deftu.minebench.api

/** Lets mods check whether a benchmark is running, for example to skip debug overlays. */
public object BenchmarkStatus {
    @Volatile
    private var current: BenchmarkPhase = BenchmarkPhase.IDLE

    @JvmStatic
    public val phase: BenchmarkPhase
        get() = current

    @JvmStatic
    public val isRunning: Boolean
        get() = current != BenchmarkPhase.IDLE

    @JvmStatic
    public val isMeasuring: Boolean
        get() = current == BenchmarkPhase.MEASURING

    /** Only MineBench itself calls this. */
    @JvmStatic
    public fun update(phase: BenchmarkPhase) {
        current = phase
    }
}
