package dev.deftu.minebench.api

public enum class MetricKind {
    /** One value per frame. Results show its mean and percentiles over the timed run. */
    PER_FRAME,
    /** One value per run, such as a total. The last value recorded wins. */
    PER_RUN,
    /** Values add up over the timed run, such as a count of cache misses. Starts at 0. */
    COUNTER,
}
