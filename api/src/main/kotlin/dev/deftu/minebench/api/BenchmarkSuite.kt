package dev.deftu.minebench.api

/**
 * A named group of [cases] that run together. MineBench runs every case [repeats] times and
 * interleaves them (A B A B, not A A B B) so heat throttling spreads evenly across cases.
 *
 * @property id unique id, such as `modid:suite`. Used on the command line and in result files.
 * @property name name shown in the MineBench screen.
 * @property description one line shown under the name. May be empty.
 * @property referenceCase id of the case the results compare the others against, or null.
 */
public class BenchmarkSuite(
    public val id: String,
    public val name: String,
    public val description: String,
    cases: List<BenchmarkCase>,
    public val referenceCase: String?,
) {
    public constructor(id: String, name: String, description: String, cases: List<BenchmarkCase>) : this(id, name, description, cases, null)

    /** The cases, in the order they run within each round. */
    public val cases: List<BenchmarkCase> = cases.toList()

    init {
        require(id.isNotBlank()) { "A suite needs an id" }
        require(this.cases.isNotEmpty()) { "Suite $id has no cases" }
        val duplicate = this.cases.groupBy { it.id }.entries.firstOrNull { it.value.size > 1 }
        require(duplicate == null) { "Suite $id has two cases with the id ${duplicate?.key}" }
        require(referenceCase == null || this.cases.any { it.id == referenceCase }) { "Suite $id has no case $referenceCase to compare against" }
    }

    public companion object {
        @JvmStatic
        public fun builder(id: String, name: String): Builder = Builder(id, name)
    }

    public class Builder internal constructor(private val id: String, private val name: String) {
        private var description = ""
        private val cases = mutableListOf<BenchmarkCase>()
        private var referenceCase: String? = null

        public fun description(description: String): Builder = apply { this.description = description }

        public fun addCase(case: BenchmarkCase): Builder = apply { cases += case }

        /** Shows the other cases' results as a change from case [caseId]. */
        public fun reference(caseId: String): Builder = apply { referenceCase = caseId }

        public fun build(): BenchmarkSuite = BenchmarkSuite(id, name, description, cases, referenceCase)
    }
}
