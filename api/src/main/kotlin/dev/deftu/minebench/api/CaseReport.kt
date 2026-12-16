package dev.deftu.minebench.api

/** A finished case. Numbers are medians across its runs, or null when it has no runs. */
public interface CaseReport {
    public val suiteId: String
    public val caseId: String
    public val name: String
    public val outcome: CaseOutcome
    public val reason: String?
    public val runs: Int
    public val averageFps: Double?
    public val low1Fps: Double?
    public val low01Fps: Double?
    public val p99FrameMs: Double?
    public val gpuFrameMs: Double?

    /** Custom metric values by id. */
    public val metrics: Map<String, Double>
}
