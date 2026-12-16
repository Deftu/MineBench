package dev.deftu.minebench.run

class FrameRecorder(capacity: Int = CAPACITY) {
    val frameNanos = IntArray(capacity)
    var count = 0
        private set
    var overflowed = false
        private set

    fun reset() {
        count = 0
        overflowed = false
    }

    fun record(nanos: Long) {
        if (count == frameNanos.size) {
            overflowed = true
            return
        }
        frameNanos[count++] = if (nanos > Int.MAX_VALUE) Int.MAX_VALUE else nanos.toInt()
    }

    companion object {
        const val CAPACITY = 1 shl 18
    }
}
