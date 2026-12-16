package dev.deftu.minebench.run

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.api.BenchmarkListener
import dev.deftu.minebench.api.CaseReport
import dev.deftu.minebench.api.SuiteReport
import dev.deftu.minebench.core.CaseResult
import dev.deftu.minebench.suite.Suites

object Events {
    fun suiteStarted(suiteId: String) = each { it.onSuiteStarted(suiteId) }

    fun caseFinished(suiteId: String, result: CaseResult): CaseReport = CaseResultReport(suiteId, result).also { report -> each { it.onCaseFinished(report) } }

    fun suiteFinished(suiteId: String, resultName: String?, aborted: String?, cases: List<CaseReport>) {
        val report = object : SuiteReport {
            override val suiteId = suiteId
            override val resultName = resultName
            override val aborted = aborted
            override val cases = cases
        }
        each { it.onSuiteFinished(report) }
    }

    private inline fun each(action: (BenchmarkListener) -> Unit) {
        for ((modId, listener) in Suites.listeners) {
            try {
                action(listener)
            } catch (error: Throwable) {
                MineBench.LOGGER.error("A MineBench listener from {} failed", modId, error)
            }
        }
    }
}
