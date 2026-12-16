package dev.deftu.minebench.api

public interface SuiteReport {
    public val suiteId: String

    /** Name of the saved result, or null when saving failed. */
    public val resultName: String?

    /** Why the suite stopped early, or null when it finished. */
    public val aborted: String?
    public val cases: List<CaseReport>
}
