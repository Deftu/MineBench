package dev.deftu.minebench.api

/**
 * What a case sees from [BenchmarkCase.setup] to [BenchmarkCase.cleanup]. One context lives for
 * one repeat. MineBench implements it; mods don't.
 */
public interface CaseContext {
    public val suiteId: String
    public val caseId: String

    /** Which repeat of the case this is, from 0. */
    public val repeat: Int

    /**
     * Declares a custom metric for this case, or returns the one already declared under [id].
     * Declare metrics in [BenchmarkCase.setup]. Values appear in the results screen, JSON and CSV
     * next to the built-in metrics.
     *
     * @param id stable id, unique within the case.
     * @param name label shown in the results.
     * @param unit unit shown after the value, such as `ms`. May be empty.
     * @param kind whether the mod reports a value per frame, one value per run, or a running count.
     */
    public fun metric(id: String, name: String, unit: String, kind: MetricKind): Metric

    /** Declares a custom metric with a direction and display precision. See [metric]. */
    public fun metric(spec: MetricSpec): Metric

    /**
     * Declares a metric that times GPU work, in milliseconds per frame. Returns a timer that does
     * nothing when the GPU can't time work; the metric is then missing from the results.
     */
    public fun gpuTimer(id: String, name: String): FrameTimer

    /** Declares a metric that times CPU work on the render thread, in milliseconds per frame. */
    public fun cpuTimer(id: String, name: String): FrameTimer

    /**
     * Stops this case and lists it as skipped with [reason]. The current run is thrown away and
     * later repeats don't run; cleanup still does, and the suite moves on to the next case.
     * Works from [BenchmarkCase.setup], [BenchmarkCase.isReady], [BenchmarkCase.onFrame] and
     * scene hooks, on any thread. The case stops at the start of the next frame.
     */
    public fun skip(reason: String)

    /** Like [skip], but lists the case as failed. */
    public fun fail(reason: String)

    /** Adds a warning shown under the case in the results. */
    public fun warn(message: String)

    /**
     * Adds a note to the case in the results, such as a mod setting the case used. A later note
     * with the same [key] replaces the earlier one.
     */
    public fun note(key: String, value: String)

    /** Runs [action] on the client thread when this repeat ends, after [BenchmarkCase.cleanup]. */
    public fun onCleanup(action: Runnable)
}
