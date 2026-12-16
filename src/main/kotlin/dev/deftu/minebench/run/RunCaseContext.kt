package dev.deftu.minebench.run

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.api.CaseContext
import dev.deftu.minebench.api.FrameTimer
import dev.deftu.minebench.api.Metric
import dev.deftu.minebench.api.MetricKind
import dev.deftu.minebench.api.MetricSpec
import dev.deftu.minebench.core.CaseStatus

class RunCaseContext(override val suiteId: String, private val state: CaseState, override val repeat: Int) : CaseContext {
    private val cleanups = ArrayList<Runnable>()

    @Volatile
    var stopStatus: CaseStatus? = null
        private set

    @Volatile
    var stopReason: String? = null
        private set

    override val caseId: String
        get() = state.case.id

    override fun metric(id: String, name: String, unit: String, kind: MetricKind): Metric = state.metrics.declare(id, name, unit, kind)

    override fun metric(spec: MetricSpec): Metric = state.metrics.declare(spec)

    override fun gpuTimer(id: String, name: String): FrameTimer = state.metrics.gpuTimer(id, name)

    override fun cpuTimer(id: String, name: String): FrameTimer = state.metrics.cpuTimer(id, name)

    override fun skip(reason: String) = stop(CaseStatus.SKIPPED, reason)

    override fun fail(reason: String) = stop(CaseStatus.FAILED, reason)

    @Synchronized
    private fun stop(status: CaseStatus, reason: String) {
        if (stopStatus != null) return
        stopReason = reason
        stopStatus = status
    }

    override fun warn(message: String) {
        synchronized(state.messages) { state.messages += message }
    }

    override fun note(key: String, value: String) {
        synchronized(state.notes) { state.notes[key] = value }
    }

    override fun onCleanup(action: Runnable) {
        cleanups += action
    }

    fun runCleanups() {
        for (action in cleanups) {
            runCatching { action.run() }.onFailure { MineBench.LOGGER.error("A cleanup action of case {} failed", caseId, it) }
        }
        cleanups.clear()
    }
}
