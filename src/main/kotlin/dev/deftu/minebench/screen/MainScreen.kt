package dev.deftu.minebench.screen

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.api.BenchmarkSuite
import dev.deftu.minebench.config.MineBenchConfig
import dev.deftu.minebench.core.Json
import dev.deftu.minebench.platform.Platform
import dev.deftu.minebench.platform.GpuTimer
import dev.deftu.minebench.platform.SystemInfo
import dev.deftu.minebench.platform.VideoSettings
import dev.deftu.minebench.run.BundledWorld
import dev.deftu.minebench.run.ResultStore
import dev.deftu.minebench.run.RunOptions
import dev.deftu.minebench.run.BenchmarkSession
import dev.deftu.minebench.run.Spark
import dev.deftu.minebench.suite.Suites
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
//? if >=1.21 {
import net.minecraft.client.gui.screens.Screen
//?} else {
/*import net.minecraft.client.gui.screen.Screen
*///?}

private val DEFAULTS = RunOptions()

class MainScreen(parent: Screen?) : BenchScreen("MineBench", parent) {
    private var suiteIndex = 0
    private var preset = false
    private var message: String? = BenchmarkSession.lastError?.let { "The last run stopped: $it" }
    private var messageColor = RED
    private var systemInfo: CompletableFuture<String>? = null
    private var caseLine = ""

    private val suites: List<BenchmarkSuite>
        get() = Suites.all

    private val suite: BenchmarkSuite?
        get() = suites.getOrNull(suiteIndex)

    override fun build() {
        MineBench.ensureSuites()
        if (suiteIndex >= suites.size) suiteIndex = 0
        updateCaseLine()
        val left = width / 2 - 155
        val right = width / 2 + 5
        var y = height / 2 - 30

        lateinit var suiteButton: BenchButton
        suiteButton = button(left, y, 310, 20, suiteLabel()) {
            suiteIndex = (suiteIndex + 1) % suites.size
            suiteButton.label(suiteLabel())
            updateCaseLine()
        }
        suiteButton.active = suites.size > 1
        y += 24

        lateinit var settingsButton: BenchButton
        settingsButton = button(left, y, 150, 20, settingsLabel()) {
            preset = !preset
            settingsButton.label(settingsLabel())
        }
        lateinit var optionsButton: BenchButton
        optionsButton = button(right, y, 150, 20, optionsLabel()) {
            MineBenchConfig.optionsButton = !MineBenchConfig.optionsButton
            optionsButton.label(optionsLabel())
        }
        y += 24

        val run = button(left, y, 150, 20, if (Platform.inWorld) "Leave world and run" else "Run") { startRun() }
        run.active = BundledWorld.available && suite != null
        button(right, y, 150, 20, "Results") { Platform.setScreen(ResultsScreen(this, null)) }
        y += 24

        button(left, y, 150, 20, "Copy system info") { copySystemInfo() }
        button(right, y, 150, 20, "Open results folder") { openFolder(ResultStore.directory) }
        y += 34

        button(width / 2 - 100, y, 200, 20, "Done") { close() }
    }

    override fun draw() {
        centered("MineBench", 20)
        val suite = suite
        var y = 40
        if (suite == null) {
            centered("No benchmarks are registered.", y, GRAY)
        } else {
            centered(caseLine, y, GRAY)
            if (suite.description.isNotEmpty()) {
                y += 12
                centered(suite.description, y, GRAY)
            }
        }
        if (!BundledWorld.available) {
            centered("This build has no benchmark world, so it can't run.", height / 2 - 46, RED)
        } else {
            centered("Your mouse is ignored during a run. Middle-click to use it again.", height / 2 - 46, GRAY)
        }

        val pending = systemInfo
        if (pending != null && pending.isDone) {
            systemInfo = null
            val text = pending.getNow(null)
            if (text != null) {
                copyToClipboard(text)
                show("System info copied. Paste it into your support ticket.", GREEN)
            } else {
                show("Couldn't read the system info.", RED)
            }
        }
        message?.let { centered(it, height - 20, messageColor) }
    }

    private fun updateCaseLine() {
        val suite = suite ?: return
        val repeats = suite.cases.map { DEFAULTS.timing(it).repeats }.distinct()
        val runs = if (repeats.size == 1) "${repeats[0]} runs each" else "up to ${repeats.max()} runs each"
        caseLine = "${suite.cases.size} ${if (suite.cases.size == 1) "case" else "cases"}, $runs. Takes about ${minutes(suite)} min."
    }

    private fun optionsLabel(): String = if (MineBenchConfig.optionsButton) "Button in Options: On" else "Button in Options: Off"

    private fun suiteLabel(): String = "Benchmark: ${suite?.name ?: "none"}"

    private fun settingsLabel(): String = if (preset) "Settings: MineBench preset" else "Settings: Your own"

    private fun minutes(suite: BenchmarkSuite): Int {
        val seconds = suite.cases.sumOf { case ->
            val timing = DEFAULTS.timing(case)
            timing.repeats * (timing.warmUpSeconds + timing.measureSeconds + 10)
        } + 30
        return ((seconds + 59) / 60).toInt()
    }

    private fun show(text: String, color: Int) {
        message = text
        messageColor = color
    }

    private fun startRun() {
        val suite = suite ?: return
        val error = BenchmarkSession.start(suite, RunOptions(preset = preset))
        if (error != null) show(error, RED)
    }

    private fun copySystemInfo() {
        if (systemInfo != null) return
        show("Reading system info...", GRAY)
        val gpu = runCatching { SystemInfo.gpu() }.getOrNull()
        val vram = SystemInfo.glVram()
        val video = VideoSettings.describe()
        val refresh = Platform.refreshRate()
        val timer = GpuTimer.supported
        val modInfo = Suites.modInfo()
        systemInfo = CompletableFuture.supplyAsync {
            val report = linkedMapOf(
                "minebench" to MineBench.VERSION,
                "minecraft" to Platform.minecraftVersion,
                "system" to SystemInfo.report(SystemInfo.host(), gpu, vram ?: runCatching { SystemInfo.nvidiaVram().get(10, TimeUnit.SECONDS) }.getOrNull(), refresh, timer, Spark.available, modInfo),
                "videoSettings" to video,
                "mods" to SystemInfo.mods(),
            )
            Json.write(report)
        }.exceptionally { null }
    }
}
