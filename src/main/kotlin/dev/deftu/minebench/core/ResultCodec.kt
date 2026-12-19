package dev.deftu.minebench.core

import dev.deftu.minebench.api.MetricDirection
import dev.deftu.minebench.api.MetricKind

object ResultCodec {
    fun toJson(result: BenchmarkResult): String = Json.write(toMap(result))

    fun fromJson(text: String): BenchmarkResult {
        // JSON object keys are always strings.
        @Suppress("UNCHECKED_CAST")
        val root = Json.parse(text) as? Map<String, Any?> ?: throw IllegalArgumentException("Not a MineBench result")
        val schema = root.num("schema").toInt()
        require(schema in 1..BenchmarkResult.SCHEMA) { "Result schema $schema is newer than this MineBench understands" }
        return fromMap(root)
    }

    private fun toMap(result: BenchmarkResult): Map<String, Any?> = linkedMapOf(
        "schema" to BenchmarkResult.SCHEMA,
        "minebench" to result.mineBenchVersion,
        "minecraft" to result.minecraftVersion,
        "startedAt" to result.startedAt,
        "finishedAt" to result.finishedAt,
        "suite" to linkedMapOf("id" to result.suiteId, "name" to result.suiteName, "reference" to result.referenceCase),
        "settings" to linkedMapOf(
            "mode" to result.settingsMode,
            "warmUpSeconds" to result.warmUpSeconds,
            "measureSeconds" to result.measureSeconds,
            "repeats" to result.repeats,
            "renderDistance" to result.renderDistance,
            "window" to listOf(result.windowWidth, result.windowHeight),
        ),
        "aborted" to result.aborted,
        "warnings" to result.warnings.map { warning(it) },
        "cases" to result.cases.map { case(it) },
        "system" to result.system,
        "videoSettings" to result.videoSettings,
        "mods" to result.mods,
    )

    private const val MOD_WARNING = "mod"

    private fun warning(warning: Warning) = linkedMapOf("id" to warning.id, "message" to warning.message)

    private fun case(case: CaseResult): Map<String, Any?> {
        val summary = case.summary
        return linkedMapOf(
            "id" to case.id,
            "name" to case.name,
            "mode" to case.mode,
            "status" to case.status.id,
            "reason" to case.reason,
            "warnings" to case.warnings.map { warning(it) } + case.messages.map { linkedMapOf("id" to MOD_WARNING, "message" to it) },
            "notes" to case.notes,
            "timing" to case.timing?.let { linkedMapOf("warmUpSeconds" to it.warmUpSeconds, "measureSeconds" to it.measureSeconds, "repeats" to it.repeats) },
            "videoSettings" to case.settings,
            "summary" to summary?.let {
                linkedMapOf(
                    "averageFps" to linkedMapOf("median" to it.averageFps.median, "min" to it.averageFps.min, "max" to it.averageFps.max, "spread" to it.averageFps.relative),
                    "low1Fps" to it.low1Fps,
                    "low01Fps" to it.low01Fps,
                    "frameTimeMs" to linkedMapOf("p50" to it.p50Ms, "p95" to it.p95Ms, "p99" to it.p99Ms),
                    "gpuFrameMs" to it.gpuMs,
                    "heapPeakMb" to it.heapPeakMb,
                    "vramUsedMb" to it.vramUsedMb,
                    "unstable" to it.unstable,
                    "metrics" to it.metrics,
                )
            },
            "metrics" to case.metricInfo.map {
                linkedMapOf(
                    "id" to it.id,
                    "name" to it.name,
                    "unit" to it.unit,
                    "kind" to it.kind.name.lowercase(),
                    "direction" to it.direction.name.lowercase(),
                    "decimals" to it.decimals,
                )
            },
            "runs" to case.runs.map { run(it) },
        )
    }

    private fun run(run: RunResult): Map<String, Any?> = linkedMapOf(
        "repeat" to run.repeat,
        "frames" to run.frames.frames,
        "durationSeconds" to run.frames.durationSeconds,
        "averageFps" to run.frames.averageFps,
        "low1Fps" to run.frames.low1Fps,
        "low01Fps" to run.frames.low01Fps,
        "frameTimeMs" to linkedMapOf(
            "mean" to run.frames.meanMs,
            "p50" to run.frames.p50Ms,
            "p90" to run.frames.p90Ms,
            "p95" to run.frames.p95Ms,
            "p99" to run.frames.p99Ms,
            "p99.9" to run.frames.p999Ms,
            "max" to run.frames.maxMs,
        ),
        "gpuFrameMs" to run.gpuMs?.let { distribution(it) },
        "memory" to linkedMapOf(
            "heapUsedStartMb" to run.memory.heapUsedStartMb,
            "heapUsedEndMb" to run.memory.heapUsedEndMb,
            "heapPeakMb" to run.memory.heapPeakMb,
            "heapMaxMb" to run.memory.heapMaxMb,
            "gcCount" to run.memory.gcCount,
            "gcMillis" to run.memory.gcMillis,
            "vramUsedMb" to run.memory.vramUsedMb,
            "vramTotalMb" to run.memory.vramTotalMb,
        ),
        "metrics" to run.metrics.associate { metric ->
            metric.id to (metric.perFrame?.let { distribution(it) } ?: metric.perRun)
        },
        "warnings" to run.warnings.map { it.id },
    )

    private fun distribution(d: Distribution) = linkedMapOf("count" to d.count, "mean" to d.mean, "p50" to d.p50, "p95" to d.p95, "p99" to d.p99, "max" to d.max)

    private fun fromMap(root: Map<String, Any?>): BenchmarkResult {
        val suite = root.obj("suite")
        val settings = root.obj("settings")
        val window = settings.list("window")
        return BenchmarkResult(
            mineBenchVersion = root.str("minebench"),
            minecraftVersion = root.str("minecraft"),
            startedAt = root.str("startedAt"),
            finishedAt = root.str("finishedAt"),
            suiteId = suite.str("id"),
            suiteName = suite.str("name"),
            settingsMode = settings.str("mode"),
            warmUpSeconds = settings.num("warmUpSeconds"),
            measureSeconds = settings.num("measureSeconds"),
            repeats = settings.num("repeats").toInt(),
            renderDistance = settings.num("renderDistance").toInt(),
            windowWidth = (window.getOrNull(0) as? Double)?.toInt() ?: 0,
            windowHeight = (window.getOrNull(1) as? Double)?.toInt() ?: 0,
            system = root.obj("system"),
            videoSettings = root.obj("videoSettings").mapValues { it.value.toString() },
            mods = root.list("mods").map { it.toString() },
            warnings = warnings(root.list("warnings")),
            cases = root.list("cases").map { readCase(it.asObj()) },
            aborted = root["aborted"] as? String,
            referenceCase = suite["reference"] as? String,
        )
    }

    private fun warnings(list: List<Any?>): Set<Warning> = list.mapNotNullTo(LinkedHashSet()) { entry ->
        val id = (entry as? Map<*, *>)?.get("id") ?: entry
        Warning.byId(id.toString())
    }

    private fun readCase(case: Map<String, Any?>): CaseResult {
        val infos = case.list("metrics").map {
            val m = it.asObj()
            MetricInfo(
                m.str("id"),
                m.str("name"),
                m.str("unit"),
                MetricKind.entries.firstOrNull { kind -> kind.name.equals(m.str("kind"), ignoreCase = true) } ?: MetricKind.PER_RUN,
                MetricDirection.entries.firstOrNull { direction -> direction.name.equals(m.str("direction"), ignoreCase = true) } ?: MetricDirection.NEUTRAL,
                (m["decimals"] as? Double)?.toInt(),
            )
        }
        val timing = case["timing"] as? Map<*, *>
        return CaseResult(
            id = case.str("id"),
            name = case.str("name"),
            mode = case.str("mode"),
            status = CaseStatus.byId(case.str("status")),
            reason = case["reason"] as? String,
            metricInfo = infos,
            runs = case.list("runs").map { readRun(it.asObj(), infos) },
            timing = timing?.asObj()?.let { RunTiming(it.num("warmUpSeconds"), it.num("measureSeconds"), it.num("repeats").toInt()) },
            settings = case.obj("videoSettings").mapValues { it.value.toString() },
            messages = case.list("warnings").mapNotNull { entry -> entry.asObj().takeIf { it["id"] == MOD_WARNING }?.str("message") },
            notes = case.obj("notes").mapValues { it.value.toString() },
        )
    }

    private fun readRun(run: Map<String, Any?>, infos: List<MetricInfo>): RunResult {
        val ft = run.obj("frameTimeMs")
        val memory = run.obj("memory")
        val metrics = run.obj("metrics")
        return RunResult(
            repeat = run.num("repeat").toInt(),
            frames = FrameStats(
                frames = run.num("frames").toInt(),
                durationSeconds = run.num("durationSeconds"),
                averageFps = run.num("averageFps"),
                low1Fps = run.num("low1Fps"),
                low01Fps = run.num("low01Fps"),
                meanMs = ft.num("mean"),
                p50Ms = ft.num("p50"),
                p90Ms = ft.num("p90"),
                p95Ms = ft.num("p95"),
                p99Ms = ft.num("p99"),
                p999Ms = ft.num("p99.9"),
                maxMs = ft.num("max"),
            ),
            gpuMs = (run["gpuFrameMs"] as? Map<*, *>)?.let { readDistribution(it.asObj()) },
            memory = MemoryStats(
                heapUsedStartMb = memory.num("heapUsedStartMb"),
                heapUsedEndMb = memory.num("heapUsedEndMb"),
                heapPeakMb = memory.num("heapPeakMb"),
                heapMaxMb = memory.num("heapMaxMb"),
                gcCount = memory.num("gcCount").toLong(),
                gcMillis = memory.num("gcMillis").toLong(),
                vramUsedMb = memory["vramUsedMb"] as? Double,
                vramTotalMb = memory["vramTotalMb"] as? Double,
            ),
            metrics = infos.mapNotNull { info ->
                when (val value = metrics[info.id]) {
                    is Map<*, *> -> MetricValue(info.id, readDistribution(value.asObj()), null)
                    is Double -> MetricValue(info.id, null, value)
                    else -> null
                }
            },
            warnings = warnings(run.list("warnings")),
        )
    }

    private fun readDistribution(d: Map<String, Any?>) = Distribution(d.num("count").toInt(), d.num("mean"), d.num("p50"), d.num("p95"), d.num("p99"), d.num("max"))

    // JSON object keys are always strings.
    @Suppress("UNCHECKED_CAST")
    private fun Any?.asObj(): Map<String, Any?> = this as? Map<String, Any?> ?: emptyMap()

    private fun Map<String, Any?>.obj(key: String): Map<String, Any?> = this[key].asObj()

    private fun Map<String, Any?>.list(key: String): List<Any?> = this[key] as? List<Any?> ?: emptyList()

    private fun Map<String, Any?>.str(key: String): String = this[key]?.toString() ?: ""

    private fun Map<String, Any?>.num(key: String): Double = this[key] as? Double ?: 0.0
}
