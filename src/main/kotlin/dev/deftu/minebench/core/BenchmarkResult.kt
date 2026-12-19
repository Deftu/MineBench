package dev.deftu.minebench.core

// One property per field of the saved result file.
@Suppress("LongParameterList")
class BenchmarkResult(
    val mineBenchVersion: String,
    val minecraftVersion: String,
    val startedAt: String,
    val finishedAt: String,
    val suiteId: String,
    val suiteName: String,
    val settingsMode: String,
    val warmUpSeconds: Double,
    val measureSeconds: Double,
    val repeats: Int,
    val renderDistance: Int,
    val windowWidth: Int,
    val windowHeight: Int,
    val system: Map<String, Any?>,
    val videoSettings: Map<String, String>,
    val mods: List<String>,
    val warnings: Set<Warning>,
    val cases: List<CaseResult>,
    val aborted: String?,
    val referenceCase: String? = null,
) {
    companion object {
        const val SCHEMA = 1
    }
}
