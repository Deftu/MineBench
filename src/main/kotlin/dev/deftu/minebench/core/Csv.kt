package dev.deftu.minebench.core

import java.util.Locale

object Csv {
    private val BASE_COLUMNS = listOf(
        "case", "name", "status", "repeat", "frames", "seconds", "avg_fps", "low1_fps", "low01_fps",
        "mean_ms", "p50_ms", "p90_ms", "p95_ms", "p99_ms", "p999_ms", "max_ms", "gpu_mean_ms", "gpu_p95_ms",
        "heap_peak_mb", "gc_count", "gc_ms", "vram_used_mb", "warnings",
    )

    fun write(result: BenchmarkResult): String {
        val metricIds = result.cases.flatMap { case -> case.metricInfo.map { it.id } }.distinct()
        val out = StringBuilder()
        row(out, BASE_COLUMNS + metricIds)
        for (case in result.cases) {
            if (case.runs.isEmpty()) {
                row(out, listOf(case.id, case.name, case.status.id) + List(BASE_COLUMNS.size - 4) { "" } + listOf(case.reason.orEmpty()) + metricIds.map { "" })
                continue
            }
            for (run in case.runs) {
                val f = run.frames
                row(
                    out,
                    listOf(
                        case.id, case.name, case.status.id, run.repeat.toString(), f.frames.toString(), n(f.durationSeconds),
                        n(f.averageFps), n(f.low1Fps), n(f.low01Fps), n(f.meanMs), n(f.p50Ms), n(f.p90Ms), n(f.p95Ms),
                        n(f.p99Ms), n(f.p999Ms), n(f.maxMs), n(run.gpuMs?.mean), n(run.gpuMs?.p95), n(run.memory.heapPeakMb),
                        run.memory.gcCount.toString(), run.memory.gcMillis.toString(), n(run.memory.vramUsedMb),
                        run.warnings.joinToString(" ") { it.id },
                    ) + metricIds.map { id -> n(run.metrics.firstOrNull { it.id == id }?.headline) }
                )
            }
            val s = case.summary ?: continue
            row(
                out,
                listOf(
                    case.id, case.name, case.status.id, "median", "", "", n(s.averageFps.median), n(s.low1Fps), n(s.low01Fps),
                    "", n(s.p50Ms), "", n(s.p95Ms), n(s.p99Ms), "", "", n(s.gpuMs), "", n(s.heapPeakMb), "", "", n(s.vramUsedMb),
                    case.warnings.joinToString(" ") { it.id },
                ) + metricIds.map { n(s.metrics[it]) }
            )
        }
        return out.toString()
    }

    private fun n(value: Double?): String = if (value == null || value.isNaN()) "" else String.format(Locale.ROOT, "%.3f", value)

    private fun escape(cell: String): String =
        if (cell.any { it in ",\"\r\n" }) "\"${cell.replace("\"", "\"\"")}\"" else cell

    private fun row(out: StringBuilder, cells: List<String>) {
        cells.forEachIndexed { i, cell ->
            if (i > 0) out.append(',')
            out.append(escape(cell))
        }
        out.append('\n')
    }
}
