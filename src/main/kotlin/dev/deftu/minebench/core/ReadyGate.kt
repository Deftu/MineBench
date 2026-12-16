package dev.deftu.minebench.core

class ReadyGate {
    enum class Decision { WAIT, START, TIMED_OUT }

    private var warmUpNanos = 0L
    private var settleNanos = 0L
    private var timeoutNanos = 0L
    private var readyAt = -1L

    val isReady: Boolean
        get() = readyAt >= 0

    fun reset(warmUpNanos: Long, settleNanos: Long, timeoutNanos: Long) {
        this.warmUpNanos = warmUpNanos
        this.settleNanos = settleNanos
        this.timeoutNanos = timeoutNanos
        readyAt = -1L
    }

    fun markReady(elapsedNanos: Long) {
        if (readyAt < 0) readyAt = elapsedNanos
    }

    fun decide(elapsedNanos: Long): Decision = when {
        readyAt >= 0 -> if (elapsedNanos >= warmUpNanos && elapsedNanos - readyAt >= settleNanos) Decision.START else Decision.WAIT
        elapsedNanos >= timeoutNanos -> Decision.TIMED_OUT
        else -> Decision.WAIT
    }
}
