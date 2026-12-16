package dev.deftu.minebench.core

class MemoryStats(
    val heapUsedStartMb: Double,
    val heapUsedEndMb: Double,
    val heapPeakMb: Double,
    val heapMaxMb: Double,
    val gcCount: Long,
    val gcMillis: Long,
    val vramUsedMb: Double?,
    val vramTotalMb: Double?,
)
