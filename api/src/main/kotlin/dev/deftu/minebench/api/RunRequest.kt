package dev.deftu.minebench.api

/**
 * How to run a suite started with [BenchmarkControl.start].
 *
 * @property preset whether to use the MineBench preset settings instead of the player's own.
 * @property cases ids of the cases to run, or null for all of them.
 */
public class RunRequest private constructor(
    public val preset: Boolean,
    public val repeats: Int,
    public val warmUpSeconds: Double,
    public val measureSeconds: Double,
    public val cases: Set<String>?,
) {
    public companion object {
        /** Own settings, 3 repeats, 5 seconds of warm-up and 20 seconds of measuring. */
        @JvmStatic
        public fun defaults(): RunRequest = Builder().build()

        @JvmStatic
        public fun builder(): Builder = Builder()
    }

    public class Builder internal constructor() {
        private var preset = false
        private var repeats = 3
        private var warmUpSeconds = 5.0
        private var measureSeconds = 20.0
        private var cases: Set<String>? = null

        public fun preset(preset: Boolean): Builder = apply { this.preset = preset }

        public fun repeats(count: Int): Builder = apply {
            require(count >= 1) { "A run needs at least one repeat" }
            repeats = count
        }

        public fun warmUpSeconds(seconds: Double): Builder = apply {
            require(seconds >= 0) { "Warm-up can't be negative" }
            warmUpSeconds = seconds
        }

        public fun measureSeconds(seconds: Double): Builder = apply {
            require(seconds > 0) { "The timed run must be longer than 0 seconds" }
            measureSeconds = seconds
        }

        public fun cases(ids: Collection<String>): Builder = apply { cases = ids.toSet() }

        public fun build(): RunRequest = RunRequest(preset, repeats, warmUpSeconds, measureSeconds, cases)
    }
}
