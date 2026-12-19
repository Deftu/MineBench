package dev.deftu.minebench.control

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.core.Json
import dev.deftu.minebench.run.ResultStore
import dev.deftu.minebench.run.RunOptions
import dev.deftu.minebench.run.BenchmarkSession
import dev.deftu.minebench.suite.Suites

object ExternalControl {
    private val DEFAULTS = RunOptions()

    @JvmStatic
    fun suites(): String {
        MineBench.ensureSuites()
        return Json.write(
            Suites.all.map { suite ->
                linkedMapOf(
                    "id" to suite.id,
                    "name" to suite.name,
                    "description" to suite.description,
                    "mod" to Suites.owner(suite.id),
                    "reference" to suite.referenceCase,
                    "cases" to suite.cases.map { case ->
                        val availability = Suites.availability(case)
                        linkedMapOf(
                            "id" to case.id,
                            "name" to case.name,
                            "mode" to Suites.modeId(case.scene),
                            "available" to availability.isAvailable,
                            "reason" to availability.reason,
                        )
                    },
                )
            }
        )
    }

    @JvmStatic
    fun start(request: String): String {
        MineBench.ensureSuites()
        val args = runCatching { Json.parse(request) as Map<*, *> }.getOrNull() ?: return error("The request isn't a JSON object")
        val suite = Suites[args["suite"]?.toString() ?: ""] ?: return error("No suite called ${args["suite"]}")
        val settings = args["settings"]?.toString()
        if (settings != null && settings != "own" && settings != "preset") return error("settings must be own or preset")
        val options = RunOptions(
            preset = settings == "preset",
            repeats = (args["repeats"] as? Double)?.toInt() ?: DEFAULTS.repeats,
            warmUpSeconds = args["warmUpSeconds"] as? Double ?: DEFAULTS.warmUpSeconds,
            measureSeconds = args["measureSeconds"] as? Double ?: DEFAULTS.measureSeconds,
            cases = (args["cases"] as? List<*>)?.map { it.toString() }?.toSet(),
        )
        val problem = BenchmarkSession.start(suite, options)
        return if (problem != null) error(problem) else Json.write(linkedMapOf("started" to true, "runs" to BenchmarkSession.status.runs))
    }

    @JvmStatic
    fun status(): String {
        val s = BenchmarkSession.status
        return Json.write(
            linkedMapOf(
                "running" to s.running,
                "phase" to s.phase,
                "suite" to s.suite,
                "case" to s.case,
                "repeat" to s.repeat,
                "run" to s.run,
                "runs" to s.runs,
                "lastResult" to (s.lastResult ?: BenchmarkSession.lastResultName),
                "error" to s.error,
            )
        )
    }

    @JvmStatic
    fun resultList(): String = Json.write(
        ResultStore.list().map { stored ->
            val result = runCatching { ResultStore.read(stored) }.getOrNull()
            linkedMapOf("name" to stored, "suite" to result?.suiteId, "startedAt" to result?.startedAt)
        }
    )

    @JvmStatic
    fun results(name: String?): String {
        val target = name ?: ResultStore.list().firstOrNull() ?: return error("No results yet")
        return runCatching { ResultStore.readText(target) }.getOrElse { error("No result called $target") }
    }

    private fun error(message: String): String = Json.write(linkedMapOf("error" to message))
}
