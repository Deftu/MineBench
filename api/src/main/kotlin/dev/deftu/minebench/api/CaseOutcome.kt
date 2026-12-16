package dev.deftu.minebench.api

public enum class CaseOutcome {
    OK,
    /** The case stopped itself with [CaseContext.skip]. */
    SKIPPED,
    FAILED,
    /** The case couldn't run here, from [BenchmarkCase.availability] or a missing mod. */
    UNAVAILABLE,
    CANCELLED,
}
