package dev.deftu.minebench.api

public fun interface SuiteRegistry {
    /** Adds [suite]. A suite whose id is already taken is rejected with an error in the log. */
    public fun register(suite: BenchmarkSuite)

    public fun addListener(listener: BenchmarkListener) {}

    /** Adds [source] to the system report, under the registering mod's id. */
    public fun addSystemInfo(source: SystemInfoSource) {}
}
