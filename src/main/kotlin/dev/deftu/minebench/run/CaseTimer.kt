package dev.deftu.minebench.run

import dev.deftu.minebench.api.FrameTimer

abstract class CaseTimer : FrameTimer {
    abstract fun frameStart(measuring: Boolean)

    abstract fun frameEnd()

    open fun discard() {}

    open fun close() {}
}
