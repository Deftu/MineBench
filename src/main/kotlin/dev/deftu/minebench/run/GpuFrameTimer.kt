package dev.deftu.minebench.run

import dev.deftu.minebench.platform.GpuQueries

class GpuFrameTimer(samples: SampleBuffer) : CaseTimer() {
    private val queries = GpuQueries(SPANS).also { it.samples = samples }

    override fun frameStart(measuring: Boolean) = queries.frameStart(measuring)

    override fun begin() = queries.begin()

    override fun end() = queries.end()

    override fun frameEnd() = queries.frameEnd()

    override fun discard() = queries.discard()

    override fun close() = queries.close()

    companion object {
        const val SPANS = 8
    }
}
