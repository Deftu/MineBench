package dev.deftu.minebench.screen

import dev.deftu.minebench.core.BenchmarkResult
import dev.deftu.minebench.core.CaseResult
import dev.deftu.minebench.api.MetricDirection
import dev.deftu.minebench.core.CaseStatus
import dev.deftu.minebench.core.CaseSummary
import dev.deftu.minebench.core.MetricInfo
import dev.deftu.minebench.run.ResultStore
import java.util.Locale
import kotlin.math.abs
//? if >=1.21 {
import net.minecraft.client.gui.screens.Screen
//?} else {
/*import net.minecraft.client.gui.screen.Screen
*///?}

class ResultsScreen(parent: Screen?, name: String?) : BenchScreen("MineBench results", parent) {
    private val stored: List<String> = ResultStore.list()
    private var index = stored.indexOf(name).coerceAtLeast(0)
    private var page = 0
    private var result: BenchmarkResult? = null
    private var baseline: BenchmarkResult? = null
    private var error: String? = null
    private var rows: List<Line> = emptyList()
    private var heading = ""

    private val headers = arrayOf("Case", "Avg FPS", "1% low", "0.1% low", "p99 ms", "GPU ms", "vs base")
    private var comparing = false
    private val numberWidths = intArrayOf(58, 40, 46, 42, 42, 46)

    private var subtitleText = ""
    private var hardwareText = ""
    private var shown = 0
    private var caseWidth = 0
    private var tableWidth = 0
    private var left = 0
    private var columns = IntArray(0)

    init {
        load()
    }

    private fun load() {
        error = null
        val entry = stored.getOrNull(index)
        result = entry?.let { runCatching { ResultStore.read(it) }.onFailure { e -> error = "Couldn't read $it: ${e.message}" }.getOrNull() }
        val baselineName = ResultStore.baseline
        baseline = if (baselineName == null || baselineName == entry) null else runCatching { ResultStore.read(baselineName) }.getOrNull()
        val reference = result?.referenceCase
        comparing = baseline != null || reference != null
        headers[headers.size - 1] = if (baseline == null && reference != null) "vs ref" else "vs base"
        rows = rows()
        heading = heading()
    }

    private val rowsPerPage: Int
        get() = ((height - 92) / 11).coerceAtLeast(3)

    private val pageCount: Int
        get() = (rows.size + rowsPerPage - 1) / rowsPerPage

    override fun build() {
        layout()
        val bottom = height - 28
        val previous = button(width / 2 - 205, bottom, 60, 20, "< Newer") { show(index - 1) }
        previous.active = index > 0
        val next = button(width / 2 - 141, bottom, 60, 20, "Older >") { show(index + 1) }
        next.active = index < stored.size - 1

        val name = stored.getOrNull(index)
        val isBaseline = name != null && name == ResultStore.baseline
        val baselineButton = button(width / 2 - 77, bottom, 100, 20, if (isBaseline) "Clear baseline" else "Set as baseline") {
            ResultStore.baseline = if (isBaseline) null else name
            show(index)
        }
        baselineButton.active = name != null
        button(width / 2 + 27, bottom, 90, 20, "Open folder") { openFolder(ResultStore.directory) }
        button(width / 2 + 121, bottom, 84, 20, "Done") { close() }

        val pages = pageCount
        page = page.coerceIn(0, (pages - 1).coerceAtLeast(0))
        if (pages > 1) {
            val up = button(width - 54, 60, 50, 20, "Up") {
                page--
                refresh()
            }
            up.active = page > 0
            val down = button(width - 54, 84, 50, 20, "Down") {
                page++
                refresh()
            }
            down.active = page < pages - 1
        }
    }

    private fun show(newIndex: Int) {
        index = newIndex
        page = 0
        load()
        refresh()
    }

    private fun layout() {
        val result = result ?: return
        val usable = width - 16 - if (pageCount > 1) 58 else 0
        subtitleText = fit(subtitle(result), width - 8)
        hardwareText = fit(hardware(result), width - 8)

        shown = if (comparing) headers.size else headers.size - 1
        var numbers = 0
        for (i in 1 until shown) numbers += numberWidths[i - 1]
        caseWidth = (usable - numbers).coerceIn(70, 170)
        tableWidth = caseWidth + numbers
        left = 8 + ((usable - tableWidth) / 2).coerceAtLeast(0)
        columns = IntArray(shown)
        for (i in 1 until shown) columns[i] = columns[i - 1] + if (i == 1) caseWidth else numberWidths[i - 2]

        for (row in rows) {
            row.fitted = if (row.cells.size == 1) fit(row.cells[0], tableWidth - row.indent) else fit(row.cells[0], caseWidth - 6)
        }
    }

    override fun draw() {
        centered(heading, 8)
        if (result == null) {
            centered(error ?: "No results yet. Run a benchmark from the MineBench screen.", height / 2 - 10, if (error != null) RED else GRAY)
            return
        }
        centered(subtitleText, 20, GRAY)
        centered(hardwareText, 31, GRAY)

        var y = 48
        for (i in 0 until shown) text(headers[i], left + columns[i], y, YELLOW)
        y += 12
        rect(left, y - 2, left + tableWidth, y - 1, GRAY)

        val start = page * rowsPerPage
        val end = minOf(start + rowsPerPage, rows.size)
        for (r in start until end) {
            val row = rows[r]
            if (row.cells.size == 1) {
                text(row.fitted, left + row.indent, y, row.color)
            } else {
                for (i in 0 until shown) {
                    val cell = if (i == 0) row.fitted else row.cells[i]
                    if (cell.isNotEmpty()) text(cell, left + columns[i], y, row.colors[i])
                }
            }
            y += 11
        }
    }

    private fun fit(text: String, maxWidth: Int): String {
        if (textWidth(text) <= maxWidth) return text
        var end = text.length
        while (end > 0 && textWidth(text.substring(0, end) + "...") > maxWidth) end--
        return text.substring(0, end) + "..."
    }

    private fun heading(): String {
        val name = stored.getOrNull(index) ?: return "MineBench results"
        val tag = if (name == ResultStore.baseline) " (baseline)" else ""
        return "Result ${index + 1} of ${stored.size}: $name$tag"
    }

    private fun subtitle(result: BenchmarkResult): String {
        val settings = if (result.settingsMode == "preset") "MineBench preset" else "own settings"
        val base = baseline?.let { "  |  Compared with ${it.startedAt.take(16).replace('T', ' ')}" }.orEmpty()
        val stopped = result.aborted?.let { "  |  Stopped early: $it" }.orEmpty()
        return "${result.suiteName}  |  Minecraft ${result.minecraftVersion}  |  $settings, ${result.renderDistance} chunks, ${result.windowWidth}x${result.windowHeight}$base$stopped"
    }

    private fun hardware(result: BenchmarkResult): String {
        @Suppress("UNCHECKED_CAST")
        val gpu = (result.system["gpu"] as? Map<String, Any?>)?.get("renderer") ?: "unknown GPU"
        val cpu = result.system["cpu"] ?: "unknown CPU"
        return "$cpu  |  $gpu"
    }

    private class Line(val cells: Array<String>, val color: Int, val colors: IntArray = IntArray(0), val indent: Int = 0) {
        var fitted = cells[0]
    }

    private fun rows(): List<Line> {
        val result = result ?: return emptyList()
        val out = ArrayList<Line>()
        for (case in result.cases) {
            val against = comparison(result, case)
            out += caseLine(case, against)
            val summary = case.summary
            if (summary != null) {
                for (info in case.metricInfo) {
                    val value = summary.metrics[info.id] ?: continue
                    out += metricLine(info, value, against?.metrics?.get(info.id))
                }
            }
            for ((key, value) in case.notes) out += Line(arrayOf("$key: $value"), GRAY, indent = 8)
            for (warning in case.warnings) out += Line(arrayOf(warning.message), YELLOW, indent = 8)
            for (message in case.messages) out += Line(arrayOf(message), YELLOW, indent = 8)
        }
        for (warning in result.warnings) out += Line(arrayOf(warning.message), YELLOW)
        return out
    }

    private fun comparison(result: BenchmarkResult, case: CaseResult): CaseSummary? {
        val baseline = baseline
        if (baseline != null) return baseline.cases.firstOrNull { it.id == case.id }?.summary
        val reference = result.referenceCase ?: return null
        if (reference == case.id) return null
        return result.cases.firstOrNull { it.id == reference }?.summary
    }

    private fun delta(value: Double, against: Double?): Double? = against?.takeIf { it > 0 }?.let { (value - it) / it * 100 }

    private fun deltaColor(delta: Double?, direction: MetricDirection, neutral: Int): Int = when {
        delta == null || abs(delta) < 2 || direction == MetricDirection.NEUTRAL -> neutral
        (delta > 0) == (direction == MetricDirection.HIGHER_IS_BETTER) -> GREEN
        else -> RED
    }

    private fun metricLine(info: MetricInfo, value: Double, against: Double?): Line {
        val delta = delta(value, against)
        val change = delta?.let { String.format(Locale.ROOT, " (%+.1f%%)", it) }.orEmpty()
        return Line(arrayOf("${info.name}: ${format(value, info.decimals)} ${info.unit}".trim() + change), deltaColor(delta, info.direction, GRAY), indent = 8)
    }

    private fun caseLine(case: CaseResult, against: CaseSummary?): Line {
        val summary = case.summary
        if (case.status != CaseStatus.OK || summary == null) {
            val reason = case.reason ?: case.status.id
            return Line(arrayOf("${case.name}: ${case.status.id}, $reason"), GRAY)
        }
        val fps = summary.averageFps
        val spread = String.format(Locale.ROOT, "%.0f ±%.0f%%", fps.median, fps.relative * 50)
        val delta = delta(fps.median, against?.averageFps?.median)
        val deltaText = delta?.let { String.format(Locale.ROOT, "%+.1f%%", it) }.orEmpty()
        val deltaColor = deltaColor(delta, MetricDirection.HIGHER_IS_BETTER, WHITE)
        return Line(
            arrayOf(case.name, spread, format(summary.low1Fps), format(summary.low01Fps), format(summary.p99Ms), summary.gpuMs?.let { format(it) } ?: "-", deltaText),
            WHITE,
            intArrayOf(WHITE, if (summary.unstable) YELLOW else WHITE, WHITE, WHITE, WHITE, WHITE, deltaColor),
        )
    }

    private fun format(value: Double, decimals: Int? = null): String = when {
        decimals != null -> String.format(Locale.ROOT, "%.${decimals}f", value)
        value >= 100 -> String.format(Locale.ROOT, "%.0f", value)
        else -> String.format(Locale.ROOT, "%.2f", value)
    }
}
