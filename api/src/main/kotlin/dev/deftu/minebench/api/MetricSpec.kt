package dev.deftu.minebench.api

/**
 * Describes a custom metric for [CaseContext.metric].
 *
 * @property id stable id, unique within the case.
 * @property name label shown in the results.
 * @property unit unit shown after the value, such as `ms`. May be empty.
 * @property decimals digits shown after the decimal point, or null to pick them from the value.
 */
public class MetricSpec private constructor(
    public val id: String,
    public val name: String,
    public val unit: String,
    public val kind: MetricKind,
    public val direction: MetricDirection,
    public val decimals: Int?,
) {
    public companion object {
        @JvmStatic
        public fun builder(id: String, name: String): Builder = Builder(id, name)
    }

    public class Builder internal constructor(private val id: String, private val name: String) {
        private var unit = ""
        private var kind = MetricKind.PER_FRAME
        private var direction = MetricDirection.NEUTRAL
        private var decimals: Int? = null

        public fun unit(unit: String): Builder = apply { this.unit = unit }

        /** Defaults to [MetricKind.PER_FRAME]. */
        public fun kind(kind: MetricKind): Builder = apply { this.kind = kind }

        /** Defaults to [MetricDirection.NEUTRAL]. */
        public fun direction(direction: MetricDirection): Builder = apply { this.direction = direction }

        public fun decimals(digits: Int): Builder = apply {
            require(digits in 0..6) { "Decimals must be from 0 to 6" }
            decimals = digits
        }

        public fun build(): MetricSpec = MetricSpec(id, name, unit, kind, direction, decimals)
    }
}
