package dev.deftu.minebench.run

import dev.deftu.minebench.api.BenchmarkCase
import dev.deftu.minebench.core.CaseStatus
import dev.deftu.minebench.core.FlightPath
import dev.deftu.minebench.core.Keyframe
import dev.deftu.minebench.core.RunResult
import dev.deftu.minebench.core.RunTiming

class CaseState(val index: Int, val case: BenchmarkCase, val timing: RunTiming) {
    val metrics = CaseMetrics()
    val runs = ArrayList<RunResult>()
    val messages = LinkedHashSet<String>()
    val notes = LinkedHashMap<String, String>()
    var included = false
    var unavailable: String? = null
    var stopStatus: CaseStatus? = null
    var stopReason: String? = null
    var error: String? = null
    var reported = false

    val path: FlightPath? by lazy {
        case.scene.cameraPath?.let { path ->
            FlightPath("custom", case.name, path.keyframes.map { Keyframe(it.seconds, it.position.x, it.position.y, it.position.z, it.position.yaw.toDouble(), it.position.pitch.toDouble()) })
        }
    }

    val finished: Boolean
        get() = unavailable != null || stopStatus != null || error != null || runs.size >= timing.repeats

    fun status(aborted: String?, abortStatus: CaseStatus): CaseStatus {
        val stopped = stopStatus
        return when {
            unavailable != null -> CaseStatus.UNAVAILABLE
            stopped != null -> stopped
            error != null -> abortStatus
            runs.size < timing.repeats -> if (aborted != null) abortStatus else CaseStatus.FAILED
            else -> CaseStatus.OK
        }
    }

    val reason: String?
        get() = unavailable ?: stopReason ?: error
}
