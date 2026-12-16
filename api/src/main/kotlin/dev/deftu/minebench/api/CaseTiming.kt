package dev.deftu.minebench.api

/**
 * How long a case warms up and measures, and how often it repeats. A null value uses what the
 * player picked for the run; a set value replaces it for this case.
 *
 * @property readyTimeoutSeconds how long [BenchmarkCase.isReady] may stay false, counted from the
 * start of the warm-up, before the case fails.
 * @property settleSeconds how long the warm-up continues after [BenchmarkCase.isReady] first
 * returns true.
 */
public class CaseTiming private constructor(
    public val warmUpSeconds: Double?,
    public val measureSeconds: Double?,
    public val repeats: Int?,
    public val readyTimeoutSeconds: Double,
    public val settleSeconds: Double,
) {
    public companion object {
        /** Uses the run's timing, a 30 second ready timeout and a 1 second settle time. */
        @JvmField
        public val DEFAULT: CaseTiming = Builder().build()

        @JvmStatic
        public fun builder(): Builder = Builder()
    }

    public class Builder internal constructor() {
        private var warmUpSeconds: Double? = null
        private var measureSeconds: Double? = null
        private var repeats: Int? = null
        private var readyTimeoutSeconds = 30.0
        private var settleSeconds = 1.0

        public fun warmUpSeconds(seconds: Double): Builder = apply {
            require(seconds >= 0) { "Warm-up can't be negative" }
            warmUpSeconds = seconds
        }

        public fun measureSeconds(seconds: Double): Builder = apply {
            require(seconds > 0) { "The timed run must be longer than 0 seconds" }
            measureSeconds = seconds
        }

        public fun repeats(count: Int): Builder = apply {
            require(count >= 1) { "A case needs at least one repeat" }
            repeats = count
        }

        public fun readyTimeoutSeconds(seconds: Double): Builder = apply {
            require(seconds > 0) { "The ready timeout must be longer than 0 seconds" }
            readyTimeoutSeconds = seconds
        }

        public fun settleSeconds(seconds: Double): Builder = apply {
            require(seconds >= 0) { "Settle time can't be negative" }
            settleSeconds = seconds
        }

        public fun build(): CaseTiming = CaseTiming(warmUpSeconds, measureSeconds, repeats, readyTimeoutSeconds, settleSeconds)
    }
}
