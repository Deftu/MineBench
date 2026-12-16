package dev.deftu.minebench.api

/** Whether a case can run, and the reason shown in the results when it can't. */
public class Availability private constructor(
    public val isAvailable: Boolean,
    public val reason: String?,
) {
    public companion object {
        private val AVAILABLE = Availability(true, null)

        @JvmStatic
        public fun available(): Availability = AVAILABLE

        @JvmStatic
        public fun unavailable(reason: String): Availability = Availability(false, reason)
    }
}
