package dev.deftu.minebench.api

public enum class BenchmarkPhase {
    IDLE,

    /** Loading the world, applying settings or waiting for chunks. */
    SETUP,

    /** Rendering before the timed run, to settle caches and compile shaders. */
    WARM_UP,

    /** Measuring. Avoid extra work now. */
    MEASURING,

    /** Restoring the world and settings after a run. */
    CLEANUP,
}
