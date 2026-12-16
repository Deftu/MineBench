package dev.deftu.minebench.api

/**
 * A custom metric. Call [record] from any thread; it stores the value into a preallocated buffer
 * and never allocates. Values recorded outside the timed run are ignored.
 */
public interface Metric {
    public fun record(value: Double)
}
