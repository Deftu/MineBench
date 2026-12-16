package dev.deftu.minebench.core

class CaseResult(
    val id: String,
    val name: String,
    val mode: String,
    val status: CaseStatus,
    val reason: String?,
    val metricInfo: List<MetricInfo>,
    val runs: List<RunResult>,
    val timing: RunTiming? = null,
    val settings: Map<String, String> = emptyMap(),
    val messages: List<String> = emptyList(),
    val notes: Map<String, String> = emptyMap(),
) {
    val summary: CaseSummary? by lazy { CaseSummary.of(runs) }

    val warnings: Set<Warning>
        get() {
            val all = runs.flatMapTo(LinkedHashSet()) { it.warnings }
            if (summary?.unstable == true) all += Warning.UNSTABLE
            return all
        }
}
