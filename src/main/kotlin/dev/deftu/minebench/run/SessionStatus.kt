package dev.deftu.minebench.run

class SessionStatus(
    val running: Boolean,
    val phase: String,
    val suite: String?,
    val case: String?,
    val repeat: Int?,
    val run: Int,
    val runs: Int,
    val lastResult: String?,
    val error: String?,
) {
    companion object {
        val IDLE = SessionStatus(false, "idle", null, null, null, 0, 0, null, null)
    }
}
