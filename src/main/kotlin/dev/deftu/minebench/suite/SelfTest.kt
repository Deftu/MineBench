package dev.deftu.minebench.suite

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.api.BenchmarkCase
import dev.deftu.minebench.api.BenchmarkListener
import dev.deftu.minebench.api.BenchmarkSuite
import dev.deftu.minebench.api.CameraPath
import dev.deftu.minebench.api.CaseCallback
import dev.deftu.minebench.api.CaseContext
import dev.deftu.minebench.api.CaseReport
import dev.deftu.minebench.api.CaseSettings
import dev.deftu.minebench.api.CaseTiming
import dev.deftu.minebench.api.FrameTimer
import dev.deftu.minebench.api.GraphicsLevel
import dev.deftu.minebench.api.Metric
import dev.deftu.minebench.api.MetricDirection
import dev.deftu.minebench.api.MetricKind
import dev.deftu.minebench.api.MetricSpec
import dev.deftu.minebench.api.Scene
import dev.deftu.minebench.api.SceneContext
import dev.deftu.minebench.api.SceneHook
import dev.deftu.minebench.api.SuiteRegistry
import dev.deftu.minebench.api.SuiteReport
import dev.deftu.minebench.api.Weather

object SelfTest {
    const val ID = "minebench:selftest"

    private val quick = CaseTiming.builder().warmUpSeconds(1.0).measureSeconds(3.0).repeats(1).build()

    fun registerSuites(registry: SuiteRegistry, scenes: SceneLibrary) {
        val pose = scenes.staticPose
        val suite = BenchmarkSuite.builder(ID, "MineBench self-test")
            .description("Checks the MineBench API in development runs.")
            .addCase(ReadyCase)
            .addCase(
                BenchmarkCase.builder("skip", "Skips itself")
                    .scene(Scene.staticTerrain())
                    .timing(quick)
                    .onFrame(SkipAfterFrames)
                    .setup { SkipAfterFrames.frames = 0 }
                    .build(),
            )
            .addCase(
                BenchmarkCase.builder("not-ready", "Never ready")
                    .scene(Scene.sky())
                    .timing(CaseTiming.builder().warmUpSeconds(1.0).measureSeconds(3.0).repeats(1).readyTimeoutSeconds(2.0).build())
                    .ready { false }
                    .build(),
            )
            .addCase(
                BenchmarkCase.builder("setup-throws", "Setup throws")
                    .scene(Scene.sky())
                    .timing(quick)
                    .setup { throw IllegalStateException("Thrown on purpose") }
                    .build(),
            )
            .addCase(
                BenchmarkCase.builder("fixed", "Fixed camera at night in rain")
                    .scene(
                        Scene.fixed(pose.x, pose.y, pose.z, pose.yaw, pose.pitch)
                            .withTime(18000)
                            .withWeather(Weather.RAIN)
                            .withHook(GlassColumn),
                    )
                    .settings(CaseSettings.builder().renderDistance(6).graphics(GraphicsLevel.FAST).build())
                    .timing(quick)
                    .build(),
            )
            .addCase(
                BenchmarkCase.builder("path", "Custom camera path")
                    .scene(
                        Scene.path(
                            CameraPath.builder()
                                .keyframe(0.0, pose.x, pose.y, pose.z, pose.yaw, pose.pitch)
                                .keyframe(3.0, pose.x + 24, pose.y + 8, pose.z, pose.yaw + 90, pose.pitch)
                                .build(),
                        ),
                    )
                    .timing(quick)
                    .build(),
            )
            .addCase(
                BenchmarkCase.builder("needs-mod", "Needs a missing mod")
                    .scene(Scene.sky())
                    .requiresMod("minebench-selftest-missing")
                    .build(),
            )
            .reference(ReadyCase.id)
            .build()
        registry.register(suite)
        registry.addListener(Listener)
        registry.addSystemInfo { mapOf("selfTest" to "registered") }
    }

    private object ReadyCase : BenchmarkCase {
        override val id = "ready"
        override val name = "Waits until ready"
        override val scene: Scene = Scene.staticTerrain()
        override val timing: CaseTiming = CaseTiming.builder().warmUpSeconds(1.0).measureSeconds(3.0).repeats(2).settleSeconds(1.0).build()

        private var firstPoll = 0L
        private var probes: Probes? = null
        private var sink = 0.0

        override fun setup(context: CaseContext) {
            firstPoll = 0L
            probes = Probes(
                frames = context.metric(MetricSpec.builder("frames", "Frames seen").kind(MetricKind.COUNTER).decimals(0).build()),
                work = context.metric(MetricSpec.builder("work", "Work result").direction(MetricDirection.HIGHER_IS_BETTER).decimals(1).build()),
                cpu = context.cpuTimer("cpu_work", "CPU work"),
                gpu = context.gpuTimer("gpu_empty", "Empty GPU span"),
            )
            context.note("repeat", context.repeat.toString())
            context.warn("This is a self-test warning.")
        }

        override fun isReady(context: CaseContext): Boolean {
            val now = System.nanoTime()
            if (firstPoll == 0L) firstPoll = now
            return now - firstPoll >= 2_000_000_000L
        }

        override fun onFrame(context: CaseContext) {
            val probes = checkNotNull(probes) { "The case wasn't set up" }
            probes.frames.record(1.0)
            probes.cpu.begin()
            var x = sink
            for (i in 0 until 2000) x += Math.sqrt(i + x)
            sink = x % 1000
            probes.cpu.end()
            probes.gpu.begin()
            probes.gpu.end()
            probes.work.record(sink)
        }

        private class Probes(val frames: Metric, val work: Metric, val cpu: FrameTimer, val gpu: FrameTimer)
    }

    private object SkipAfterFrames : CaseCallback {
        var frames = 0

        override fun run(context: CaseContext) {
            if (++frames == 60) context.skip("Skipped on purpose after 60 frames")
        }
    }

    private object GlassColumn : SceneHook {
        override fun setup(scene: SceneContext) {
            val x = Math.floor(scene.cameraX).toInt() + 3
            val y = Math.floor(scene.cameraY).toInt()
            val z = Math.floor(scene.cameraZ).toInt()
            for (dy in -1..1) scene.setBlock(x, y + dy, z, "minecraft:glass")
        }
    }

    private object Listener : BenchmarkListener {
        override fun onSuiteStarted(suiteId: String) {
            MineBench.LOGGER.info("[self-test] suite started: {}", suiteId)
        }

        override fun onCaseFinished(report: CaseReport) {
            MineBench.LOGGER.info("[self-test] case {}: {} ({}) runs={} fps={} metrics={}", report.caseId, report.outcome, report.reason, report.runs, report.averageFps, report.metrics)
        }

        override fun onSuiteFinished(report: SuiteReport) {
            MineBench.LOGGER.info("[self-test] suite finished: {} result={} aborted={} cases={}", report.suiteId, report.resultName, report.aborted, report.cases.size)
        }
    }
}
