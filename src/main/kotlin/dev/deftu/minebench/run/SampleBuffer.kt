package dev.deftu.minebench.run

class SampleBuffer(capacity: Int = FrameRecorder.CAPACITY) {
    val values = DoubleArray(capacity)
    var count = 0
        private set

    fun reset() {
        count = 0
    }

    fun add(value: Double) {
        if (count < values.size) values[count++] = value
    }
}
