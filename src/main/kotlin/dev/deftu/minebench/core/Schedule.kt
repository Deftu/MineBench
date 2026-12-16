package dev.deftu.minebench.core

object Schedule {
    fun interleaved(caseIndices: List<Int>, repeats: IntArray): List<ScheduledRun> {
        val runs = ArrayList<ScheduledRun>(repeats.sum())
        val rounds = repeats.maxOrNull() ?: 0
        for (repeat in 0 until rounds) {
            caseIndices.forEachIndexed { i, case -> if (repeat < repeats[i]) runs += ScheduledRun(case, repeat) }
        }
        return runs
    }
}
