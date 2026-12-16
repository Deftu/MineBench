package dev.deftu.minebench.run

import dev.deftu.minebench.core.BenchmarkResult
import dev.deftu.minebench.core.Csv
import dev.deftu.minebench.core.ResultCodec
import dev.deftu.minebench.platform.Platform
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ResultStore {
    private val STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")

    val directory: File
        get() = File(Platform.gameDirectory, "minebench/results")

    private val baselineFile: File
        get() = File(Platform.gameDirectory, "minebench/baseline.txt")

    fun write(result: BenchmarkResult): String {
        directory.mkdirs()
        val name = "${LocalDateTime.now().format(STAMP)}_${result.suiteId.replace(Regex("[^A-Za-z0-9._-]"), "-")}"
        File(directory, "$name.json").writeText(ResultCodec.toJson(result))
        File(directory, "$name.csv").writeText(Csv.write(result))
        return name
    }

    fun list(): List<String> = (directory.listFiles { f -> f.isFile && f.name.endsWith(".json") } ?: emptyArray())
        .sortedByDescending { it.name }
        .map { it.name.removeSuffix(".json") }

    fun read(name: String): BenchmarkResult = ResultCodec.fromJson(File(directory, "$name.json").readText())

    fun readText(name: String): String = File(directory, "$name.json").readText()

    private var baselineLoaded = false
    private var baselineName: String? = null

    var baseline: String?
        get() {
            if (!baselineLoaded) {
                baselineLoaded = true
                baselineName = baselineFile.takeIf { it.exists() }?.readText()?.trim()?.takeIf { File(directory, "$it.json").exists() }
            }
            return baselineName
        }
        set(value) {
            baselineLoaded = true
            baselineName = value
            if (value == null) baselineFile.delete() else {
                baselineFile.parentFile.mkdirs()
                baselineFile.writeText(value)
            }
        }
}
