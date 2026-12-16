package dev.deftu.minebench.api

/** Hears about suites as they run. Add one with [SuiteRegistry.addListener]. All calls come on the client thread. */
public interface BenchmarkListener {
    public fun onSuiteStarted(suiteId: String) {}

    /** A case ran all its repeats, or stopped. Cases that never ran are reported when the suite ends. */
    public fun onCaseFinished(report: CaseReport) {}

    /** The suite ended and its result was saved. */
    public fun onSuiteFinished(report: SuiteReport) {}
}
