package dev.deftu.minebench.run

import dev.deftu.minebench.api.CaseOutcome
import dev.deftu.minebench.api.CaseReport
import dev.deftu.minebench.core.CaseResult
import dev.deftu.minebench.core.CaseStatus

class CaseResultReport(override val suiteId: String, result: CaseResult) : CaseReport {
    override val caseId = result.id
    override val name = result.name
    override val outcome = when (result.status) {
        CaseStatus.OK -> CaseOutcome.OK
        CaseStatus.UNAVAILABLE -> CaseOutcome.UNAVAILABLE
        CaseStatus.SKIPPED -> CaseOutcome.SKIPPED
        CaseStatus.FAILED -> CaseOutcome.FAILED
        CaseStatus.CANCELLED -> CaseOutcome.CANCELLED
    }
    override val reason = result.reason
    override val runs = result.runs.size
    private val summary = result.summary
    override val averageFps = summary?.averageFps?.median
    override val low1Fps = summary?.low1Fps
    override val low01Fps = summary?.low01Fps
    override val p99FrameMs = summary?.p99Ms
    override val gpuFrameMs = summary?.gpuMs
    override val metrics: Map<String, Double> = summary?.metrics.orEmpty()
}
