package dev.deftu.minebench.core

import kotlin.math.abs

object Gpus {
    private val INTEGRATED = listOf(
        Regex("""intel\(r\) (u?hd|iris)""", RegexOption.IGNORE_CASE),
        Regex("""intel.*(hd|uhd|iris|graphics \d{3,4})""", RegexOption.IGNORE_CASE),
        Regex("""amd radeon\(tm\) graphics""", RegexOption.IGNORE_CASE),
        Regex("""radeon\(tm\) (vega \d+ )?graphics""", RegexOption.IGNORE_CASE),
        Regex("""radeon (vega|\d{3}m)\b""", RegexOption.IGNORE_CASE),
        Regex("""\bapple m\d""", RegexOption.IGNORE_CASE),
        Regex("""mali|adreno|powervr""", RegexOption.IGNORE_CASE),
    )
    private val DISCRETE = Regex("""\barc\b|geforce|rtx|gtx|quadro|radeon rx|radeon pro""", RegexOption.IGNORE_CASE)

    fun isIntegrated(renderer: String): Boolean? {
        if (renderer.isBlank()) return null
        if (DISCRETE.containsMatchIn(renderer)) return false
        if (INTEGRATED.any { it.containsMatchIn(renderer) }) return true
        return null
    }

    fun looksVsynced(p50Ms: Double, averageFps: Double, refreshRate: Int): Boolean {
        if (refreshRate <= 0 || p50Ms <= 0.0) return false
        val interval = 1000.0 / refreshRate
        return abs(p50Ms - interval) / interval < 0.03 && averageFps <= refreshRate * 1.02
    }
}
