package dev.deftu.minebench.run

class CpuFrameTimer(private val samples: SampleBuffer) : CaseTimer() {
    private var counting = false
    private var used = false
    private var open = false
    private var started = 0L
    private var total = 0L

    override fun frameStart(measuring: Boolean) {
        counting = measuring
        used = false
        open = false
        total = 0L
    }

    override fun begin() {
        if (!counting) return
        started = System.nanoTime()
        open = true
    }

    override fun end() {
        if (!open) return
        total += System.nanoTime() - started
        open = false
        used = true
    }

    override fun frameEnd() {
        if (counting && used) samples.add(total / 1_000_000.0)
        counting = false
    }
}
