package dev.deftu.minebench.api

/**
 * Starts and stops benchmarks from code. [get] returns null when MineBench isn't installed or
 * hasn't started yet. Call everything on the client thread.
 */
public interface BenchmarkControl {
    /** Starts the suite [suiteId]. Returns null once it has started, or the reason it couldn't. */
    public fun start(suiteId: String, request: RunRequest): String?

    /** Stops the running suite, if any. Its result is saved with the runs done so far. */
    public fun cancel()

    /** Opens the MineBench screen. */
    public fun openScreen()

    public companion object {
        @Volatile
        private var instance: BenchmarkControl? = null

        @JvmStatic
        public fun get(): BenchmarkControl? = instance

        /** Only MineBench calls this. */
        @JvmStatic
        public fun install(control: BenchmarkControl) {
            instance = control
        }
    }
}
