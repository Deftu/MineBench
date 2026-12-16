package dev.deftu.minebench.platform

import dev.deftu.minebench.run.SampleBuffer

object GpuTimer {
    private val frame = GpuQueries(1)

    val supported: Boolean
        get() = frame.supported

    var samples: SampleBuffer?
        get() = frame.samples
        set(value) {
            frame.samples = value
        }

    fun frameStart(measuring: Boolean) {
        frame.frameStart(measuring)
        frame.begin()
    }

    fun frameEnd() {
        frame.frameEnd()
    }

    fun discard() {
        frame.discard()
    }
}
