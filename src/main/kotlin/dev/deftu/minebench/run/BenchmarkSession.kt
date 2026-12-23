package dev.deftu.minebench.run

import dev.deftu.minebench.MineBench
import dev.deftu.minebench.api.BenchmarkCase
import dev.deftu.minebench.api.BenchmarkPhase
import dev.deftu.minebench.api.BenchmarkStatus
import dev.deftu.minebench.api.BenchmarkSuite
import dev.deftu.minebench.api.CaseReport
import dev.deftu.minebench.api.SceneMode
import dev.deftu.minebench.api.Weather
import dev.deftu.minebench.core.BenchmarkResult
import dev.deftu.minebench.core.CameraPose
import dev.deftu.minebench.core.CaseResult
import dev.deftu.minebench.core.CaseStatus
import dev.deftu.minebench.core.FlightPath
import dev.deftu.minebench.core.Gamerules
import dev.deftu.minebench.core.Gpus
import dev.deftu.minebench.core.MemoryStats
import dev.deftu.minebench.core.ReadyGate
import dev.deftu.minebench.core.RunResult
import dev.deftu.minebench.core.Schedule
import dev.deftu.minebench.core.ScheduledRun
import dev.deftu.minebench.core.Statistics
import dev.deftu.minebench.core.Warning
import dev.deftu.minebench.platform.Camera
import dev.deftu.minebench.platform.Platform
import dev.deftu.minebench.platform.GpuInfo
import dev.deftu.minebench.platform.GpuTimer
import dev.deftu.minebench.platform.Knob
import dev.deftu.minebench.platform.SettingsSnapshot
import dev.deftu.minebench.platform.SystemInfo
import dev.deftu.minebench.platform.Vram
import dev.deftu.minebench.platform.VideoSettings
import dev.deftu.minebench.platform.WorldState
import dev.deftu.minebench.suite.SceneLibrary
import dev.deftu.minebench.suite.Suites
import dev.deftu.minebench.screen.ResultsScreen
import net.minecraft.server.MinecraftServer
import java.lang.management.GarbageCollectorMXBean
import java.lang.management.ManagementFactory
import java.time.Instant
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

object BenchmarkSession {
    private enum class Step { OPEN_WORLD, INSTALL_WORLD, WAIT_WORLD, WORLD_SETUP, RUN_SETUP, WAIT_BUILT, WARM_UP, MEASURE, RUN_CLEANUP, FINISH }

    private const val WORLD_TIMEOUT_NS = 180_000_000_000L
    private const val BUILD_TIMEOUT_NS = 60_000_000_000L
    private const val BUILD_MIN_NS = 2_000_000_000L
    private const val BUILD_STABLE_NS = 1_000_000_000L
    private const val SERVER_TIMEOUT_NS = 30_000_000_000L
    private const val HOOK_TICK_NS = 50_000_000L

    @Volatile
    @JvmStatic
    var active = false
        private set

    @Volatile
    var recording = false
        private set

    @Volatile
    var status = SessionStatus.IDLE
        private set

    private val recorder = FrameRecorder()
    private val gpuSamples = SampleBuffer()
    private val pose = CameraPose()
    private var posing = false
    private var updating = false

    @Volatile
    private var mouseEnabled = true

    private var plan: Plan? = null
    private val suite: BenchmarkSuite get() = currentPlan().suite
    private val options: RunOptions get() = currentPlan().options
    private val scenes: SceneLibrary get() = currentPlan().scenes
    private var step = Step.OPEN_WORLD
    private var stepStart = 0L

    @Volatile
    private var warmUpStart = 0L
    private var lastFrame = 0L
    private var frameIndex = 0L

    private var startedAt = ""
    private var snapshot: SettingsSnapshot? = null
    private var gpu: GpuInfo? = null
    private var host: CompletableFuture<Map<String, Any?>>? = null
    private var globalWarnings = LinkedHashSet<Warning>()
    private var refreshRate = 0
    private var serverTask: CompletableFuture<Unit>? = null

    private var schedule: List<ScheduledRun> = emptyList()
    private var runIndex = 0
    private var states: List<CaseState> = emptyList()
    private val reports = ArrayList<CaseReport>()

    private var current: CaseState? = null
    private var caseContext: RunCaseContext? = null
    private var timers: ArrayList<CaseTimer>? = null
    private var caseSettings: List<Pair<Knob, Any>>? = null
    private val gate = ReadyGate()

    @Volatile
    private var sceneContext: RunSceneContext? = null
    private var path: FlightPath? = null
    private var measureStart = 0L
    private var nextHookTick = 0L
    private var focusLost = false
    private var buildTimedOut = false
    private var heapStart = 0L
    private var heapPeak = 0L
    private var gcCountStart = 0L
    private var gcTimeStart = 0L
    private var vram: CompletableFuture<Vram?>? = null
    private var installTask: CompletableFuture<Void>? = null

    @Volatile
    private var saving = false
    private var stableSince = 0L
    private var lastChunks = -1
    private var lastSections = -1

    private val collectors: List<GarbageCollectorMXBean> = ManagementFactory.getGarbageCollectorMXBeans()
    private val hookTick = Runnable {
        val scene = sceneContext ?: return@Runnable
        runCatching { scene.hook.tick(scene) }.onFailure { MineBench.LOGGER.error("A scene hook failed", it) }
    }

    @Volatile
    var lastResultName: String? = null
        private set

    @Volatile
    var lastError: String? = null
        private set

    fun start(suite: BenchmarkSuite, options: RunOptions): String? {
        if (active || saving) return "A benchmark is already running."
        if (!BundledWorld.available) return "This MineBench build has no bundled world."
        if (Platform.inWorld) Platform.leaveWorld()
        plan = Plan(suite, options, BundledWorld.scenes())
        states = suite.cases.mapIndexed { index, case -> CaseState(index, case, options.timing(case)) }
        reports.clear()
        globalWarnings = LinkedHashSet()
        lastError = null
        val selected = ArrayList<CaseState>()
        for (state in states) {
            if (options.cases != null && state.case.id !in options.cases) continue
            state.included = true
            val availability = Suites.availability(state.case)
            if (availability.isAvailable) selected += state else state.unavailable = availability.reason ?: "Unavailable"
            Spark.declare(state.metrics)
        }
        if (states.none { it.included }) return "No case matches the filter."
        schedule = Schedule.interleaved(selected.map { it.index }, IntArray(selected.size) { selected[it].timing.repeats })
        runIndex = 0
        startedAt = Instant.now().toString()
        host = CompletableFuture.supplyAsync { SystemInfo.host() }
        mouseEnabled = false
        active = true
        enter(Step.OPEN_WORLD, System.nanoTime())
        MineBench.LOGGER.info("Starting MineBench suite {} with {} runs", suite.id, schedule.size)
        Events.suiteStarted(suite.id)
        return null
    }

    fun cancel(reason: String) {
        if (!active) return
        abort(reason, CaseStatus.CANCELLED)
    }

    @JvmStatic
    fun onFrameStart() {
        if (!active) return
        val now = System.nanoTime()
        val measuring = step == Step.MEASURE
        if (measuring) {
            recorder.record(now - lastFrame)
            if (!Platform.isWindowFocused) focusLost = true
            if ((++frameIndex and 15L) == 0L) {
                val runtime = Runtime.getRuntime()
                val used = runtime.totalMemory() - runtime.freeMemory()
                if (used > heapPeak) heapPeak = used
            }
        }
        lastFrame = now
        GpuTimer.frameStart(measuring)
        val timers = timers
        if (timers != null) for (i in timers.indices) timers[i].frameStart(measuring)
        if (updating) return
        updating = true
        try {
            update(now)
        } catch (error: Throwable) {
            MineBench.LOGGER.error("MineBench failed", error)
            abort("MineBench failed: ${error.message ?: error.javaClass.simpleName}", CaseStatus.FAILED)
        } finally {
            updating = false
        }
    }

    @JvmStatic
    fun onFrameEnd() {
        if (!active) return
        if (step == Step.MEASURE) {
            val state = current
            val context = caseContext
            if (state != null && context != null) {
                try {
                    state.case.onFrame(context)
                } catch (error: Throwable) {
                    MineBench.LOGGER.error("onFrame of case {} failed", state.case.id, error)
                    context.fail("onFrame failed: ${message(error)}")
                }
            }
        }
        val timers = timers
        if (timers != null) for (i in timers.indices) timers[i].frameEnd()
        GpuTimer.frameEnd()
    }

    @JvmStatic
    fun onBeforeRender() {
        if (posing) Camera.apply(pose)
    }

    @JvmStatic
    fun blocksMouse(): Boolean = active && !mouseEnabled

    @JvmStatic
    fun onMouseButton(button: Int, pressed: Boolean): Boolean {
        if (!blocksMouse()) return false
        if (button == 2 && pressed) {
            mouseEnabled = true
            MineBench.LOGGER.info("Mouse input turned back on for this benchmark run")
        }
        return true
    }

    @JvmStatic
    fun onGameStop() {
        if (active) abort("The game was closed during the benchmark.", CaseStatus.CANCELLED, quitting = true)
    }

    private fun currentPlan(): Plan = checkNotNull(plan) { "No benchmark has been started" }

    private fun currentCase(): BenchmarkCase? = scheduledState()?.case

    private fun scheduledState(): CaseState? = schedule.getOrNull(runIndex)?.let { states[it.caseIndex] }

    private fun enter(next: Step, now: Long) {
        step = next
        stepStart = now
        BenchmarkStatus.update(
            when (next) {
                Step.WARM_UP -> BenchmarkPhase.WARM_UP
                Step.MEASURE -> BenchmarkPhase.MEASURING
                Step.RUN_CLEANUP, Step.FINISH -> BenchmarkPhase.CLEANUP
                else -> BenchmarkPhase.SETUP
            },
        )
        publishStatus()
    }

    private fun publishStatus() {
        val run = schedule.getOrNull(runIndex)
        status = SessionStatus(
            running = active || saving,
            phase = BenchmarkStatus.phase.name.lowercase(),
            suite = if (active) suite.id else null,
            case = if (active) currentCase()?.id else null,
            repeat = run?.repeat,
            run = runIndex,
            runs = schedule.size,
            lastResult = lastResultName,
            error = lastError,
        )
    }

    private fun update(now: Long) {
        val elapsed = now - stepStart
        when (step) {
            Step.OPEN_WORLD -> {
                installTask = CompletableFuture.runAsync {
                    OptionsBackup.write()
                    BundledWorld.install()
                }
                enter(Step.INSTALL_WORLD, now)
            }

            Step.INSTALL_WORLD -> {
                val task = installTask ?: return
                if (!task.isDone) return
                installTask = null
                if (task.isCompletedExceptionally) {
                    abort("Couldn't copy the bundled world.", CaseStatus.FAILED)
                    return
                }
                enter(Step.WAIT_WORLD, now)
                Platform.openWorld(BundledWorld.FOLDER)
            }

            Step.WAIT_WORLD -> {
                if (Platform.inWorld && Platform.integratedServer != null && Platform.screen == null) {
                    if (!mouseEnabled) Platform.releaseMouse()
                    Platform.clearToasts()
                    gpu = SystemInfo.gpu()
                    refreshRate = Platform.refreshRate()
                    if (gpu?.integrated ?: gpu?.renderer?.let { Gpus.isIntegrated(it) } == true) globalWarnings += Warning.INTEGRATED_GPU
                    snapshot = VideoSettings.apply(options.preset)
                    val set = MineBench.ruleSet
                    serverTask = onServer { server ->
                        for (command in Gamerules.commands(set)) Platform.runCommand(server, command)
                        Platform.runCommand(server, Gamerules.spectator(set))
                        Platform.runCommand(server, Gamerules.clearEntities(set))
                    }
                    enter(Step.WORLD_SETUP, now)
                } else if (elapsed > WORLD_TIMEOUT_NS) {
                    abort("The bundled world didn't load in time.", CaseStatus.FAILED)
                }
            }

            Step.WORLD_SETUP -> if (serverDone(elapsed)) nextRun(now)

            Step.RUN_SETUP -> finishRunSetup(now, elapsed)

            Step.WAIT_BUILT -> {
                if (screenOpened() || checkStop(now)) return
                if (worldBuilt(now, elapsed)) {
                    nextHookTick = now
                    Platform.clearToasts()
                    if (SystemInfo.glVram() == null) vram = SystemInfo.nvidiaVram()
                    val state = checkNotNull(current)
                    val timing = state.case.timing
                    gate.reset(seconds(state.timing.warmUpSeconds), seconds(timing.settleSeconds), seconds(timing.readyTimeoutSeconds))
                    warmUpStart = now
                    enter(Step.WARM_UP, now)
                }
            }

            Step.WARM_UP -> {
                if (screenOpened()) return
                tickHook(now)
                val state = checkNotNull(current)
                val context = checkNotNull(caseContext)
                if (!gate.isReady) {
                    val ready = try {
                        state.case.isReady(context)
                    } catch (error: Throwable) {
                        MineBench.LOGGER.error("The ready check of case {} failed", state.case.id, error)
                        context.fail("The ready check failed: ${message(error)}")
                        false
                    }
                    if (ready) gate.markReady(elapsed)
                }
                if (checkStop(now)) return
                when (gate.decide(elapsed)) {
                    ReadyGate.Decision.START -> beginMeasure(now)
                    ReadyGate.Decision.TIMED_OUT -> stopCase(CaseStatus.FAILED, "Wasn't ready after ${format(state.case.timing.readyTimeoutSeconds)} seconds", now)
                    ReadyGate.Decision.WAIT -> {}
                }
            }

            Step.MEASURE -> {
                if (screenOpened()) return
                tickHook(now)
                if (checkStop(now)) return
                val t = (now - measureStart) / 1e9
                path?.sample(t, pose)
                if (t >= checkNotNull(current).timing.measureSeconds) endMeasure(now)
            }

            Step.RUN_CLEANUP -> {
                if (!serverDone(elapsed)) return
                scheduledState()?.let { report(it) }
                runIndex++
                nextRun(now)
            }

            Step.FINISH -> finish(null)
        }
    }

    private fun finishRunSetup(now: Long, elapsed: Long) {
        val task = serverTask
        if (task != null) {
            if (!task.isDone) {
                check(elapsed <= SERVER_TIMEOUT_NS) { "The integrated server stopped answering" }
                return
            }
            serverTask = null
            val error = runCatching { task.get() }.exceptionOrNull()
            if (error != null) {
                val cause = error.cause ?: error
                MineBench.LOGGER.error("Scene setup of case {} failed", currentCase()?.id, cause)
                stopCase(CaseStatus.FAILED, "The scene setup failed: ${message(cause)}", now)
                return
            }
        }
        if (!checkStop(now)) enter(Step.WAIT_BUILT, now)
    }

    private fun nextRun(now: Long) {
        while (runIndex < schedule.size && states[schedule[runIndex].caseIndex].stopStatus != null) runIndex++
        val run = schedule.getOrNull(runIndex)
        if (run == null) {
            enter(Step.FINISH, now)
            return
        }
        setupCase(states[run.caseIndex], run.repeat, now)
    }

    private fun setupCase(state: CaseState, repeat: Int, now: Long) {
        val case = state.case
        val scene = case.scene
        val context = RunCaseContext(suite.id, state, repeat)
        current = state
        caseContext = context
        timers = state.metrics.timers
        path = if (scene.mode == SceneMode.FLIGHT) state.path ?: scenes.path(scene.flightPath) else null
        when (scene.mode) {
            SceneMode.FLIGHT -> checkNotNull(path).sample(0.0, pose)
            SceneMode.STATIC_TERRAIN -> copy(scenes.staticPose)
            SceneMode.SKY -> copy(scenes.skyPose)
            SceneMode.FIXED -> checkNotNull(scene.position).let { pose.set(it.x, it.y, it.z, it.yaw, it.pitch) }
        }
        posing = true
        caseSettings = case.settings?.let { VideoSettings.applyCase(it) }
        try {
            case.setup(context)
        } catch (error: Throwable) {
            MineBench.LOGGER.error("Setup of case {} failed", case.id, error)
            context.fail("Setup failed: ${message(error)}")
        }
        val start = CameraPose().set(pose.x, pose.y, pose.z, pose.yaw, pose.pitch)
        val set = MineBench.ruleSet
        serverTask = onServer { server ->
            Platform.runCommand(server, Gamerules.clearEntities(set))
            Platform.runCommand(server, Gamerules.teleport(start.x, start.y, start.z, start.yaw, start.pitch))
            Platform.runCommand(server, Gamerules.time(scene.timeOfDay ?: Gamerules.NOON))
            Platform.runCommand(server, Gamerules.weather(set, scene.weather ?: Weather.CLEAR))
            val hook = scene.hook
            if (hook != null) {
                val scene = RunSceneContext(server, start, hook) {
                    val since = warmUpStart
                    if (since == 0L) 0.0 else (System.nanoTime() - since) / 1e9
                }
                sceneContext = scene
                hook.setup(scene)
            } else {
                sceneContext = null
            }
        }
        stableSince = 0L
        lastChunks = -1
        lastSections = -1
        buildTimedOut = false
        warmUpStart = 0L
        enter(Step.RUN_SETUP, now)
    }

    private fun copy(from: CameraPose) {
        pose.set(from.x, from.y, from.z, from.yaw, from.pitch)
    }

    private fun beginMeasure(now: Long) {
        recorder.reset()
        gpuSamples.reset()
        GpuTimer.discard()
        GpuTimer.samples = gpuSamples
        checkNotNull(current).metrics.resetAll()
        focusLost = false
        frameIndex = 0
        val runtime = Runtime.getRuntime()
        heapStart = runtime.totalMemory() - runtime.freeMemory()
        heapPeak = heapStart
        gcCountStart = collectors.sumOf { it.collectionCount.coerceAtLeast(0) }
        gcTimeStart = collectors.sumOf { it.collectionTime.coerceAtLeast(0) }
        measureStart = now
        recording = true
        enter(Step.MEASURE, now)
    }

    private fun endMeasure(now: Long) {
        val run = schedule[runIndex]
        val state = checkNotNull(current)
        Spark.record(state.metrics)
        recording = false
        val runtime = Runtime.getRuntime()
        val heapEnd = runtime.totalMemory() - runtime.freeMemory()
        val frames = Statistics.frames(recorder.frameNanos, recorder.count, now - measureStart)
        val warnings = LinkedHashSet<Warning>()
        if (focusLost) warnings += Warning.FOCUS_LOST
        if (buildTimedOut) warnings += Warning.TIMEOUT
        if (recorder.overflowed) warnings += Warning.FRAME_BUFFER_FULL
        if (Gpus.looksVsynced(frames.p50Ms, frames.averageFps, refreshRate)) warnings += Warning.VSYNC_FORCED
        val vramNow = SystemInfo.glVram() ?: vram?.getNow(null)
        state.runs += RunResult(
            repeat = run.repeat,
            frames = frames,
            gpuMs = if (gpuSamples.count > 0) Statistics.distribution(gpuSamples.values, gpuSamples.count) else null,
            memory = MemoryStats(
                heapUsedStartMb = heapStart / 1_048_576.0,
                heapUsedEndMb = heapEnd / 1_048_576.0,
                heapPeakMb = maxOf(heapPeak, heapEnd) / 1_048_576.0,
                heapMaxMb = runtime.maxMemory() / 1_048_576.0,
                gcCount = collectors.sumOf { it.collectionCount.coerceAtLeast(0) } - gcCountStart,
                gcMillis = collectors.sumOf { it.collectionTime.coerceAtLeast(0) } - gcTimeStart,
                vramUsedMb = vramNow?.usedMb,
                vramTotalMb = vramNow?.totalMb,
            ),
            metrics = state.metrics.results(),
            warnings = warnings,
        )
        GpuTimer.samples = null
        cleanupCase(now)
    }

    private fun stopCase(status: CaseStatus, reason: String, now: Long) {
        val state = current ?: return
        if (state.stopStatus == null) {
            state.stopStatus = status
            state.stopReason = reason
        }
        MineBench.LOGGER.info("Case {} stopped: {}", state.case.id, reason)
        recording = false
        GpuTimer.samples = null
        cleanupCase(now)
    }

    private fun checkStop(now: Long): Boolean {
        val context = caseContext ?: return false
        val status = context.stopStatus ?: return false
        stopCase(status, context.stopReason.orEmpty(), now)
        return true
    }

    private fun cleanupCase(now: Long) {
        posing = false
        val state = current
        val context = caseContext
        if (state != null && context != null) {
            runCatching { state.case.cleanup(context) }.onFailure { MineBench.LOGGER.error("Cleanup of case {} failed", state.case.id, it) }
            context.runCleanups()
        }
        caseSettings?.let { values -> runCatching { VideoSettings.restoreCase(values) }.onFailure { MineBench.LOGGER.error("Couldn't restore the case's video settings", it) } }
        caseSettings = null
        current = null
        caseContext = null
        timers = null
        val scene = sceneContext
        sceneContext = null
        serverTask = onServer { scene?.cleanup() }
        enter(Step.RUN_CLEANUP, now)
    }

    private fun worldBuilt(now: Long, elapsed: Long): Boolean {
        if (elapsed > BUILD_TIMEOUT_NS) {
            buildTimedOut = true
            return true
        }
        val chunks = WorldState.loadedChunks()
        val sections = WorldState.renderedSections()
        val idle = WorldState.buildQueueEmpty() && WorldState.lightIdle() && chunks > 0
        if (!idle || chunks != lastChunks || sections != lastSections) {
            lastChunks = chunks
            lastSections = sections
            stableSince = 0L
            return false
        }
        if (stableSince == 0L) stableSince = now
        return elapsed >= BUILD_MIN_NS && now - stableSince >= BUILD_STABLE_NS
    }

    private fun tickHook(now: Long) {
        if (sceneContext == null || now < nextHookTick) return
        nextHookTick = now + HOOK_TICK_NS
        Platform.integratedServer?.let { Platform.executeOnServer(it, hookTick) }
    }

    private fun screenOpened(): Boolean {
        if (Platform.screen == null) return false
        abort("A screen opened during the benchmark, so it stopped.", CaseStatus.CANCELLED)
        return true
    }

    private fun serverDone(elapsed: Long): Boolean {
        val task = serverTask ?: return true
        if (!task.isDone) {
            check(elapsed <= SERVER_TIMEOUT_NS) { "The integrated server stopped answering" }
            return false
        }
        serverTask = null
        task.get()
        return true
    }

    private fun onServer(action: (MinecraftServer) -> Unit): CompletableFuture<Unit> {
        val future = CompletableFuture<Unit>()
        val server = Platform.integratedServer ?: return future.also { it.completeExceptionally(IllegalStateException("No integrated server")) }
        Platform.executeOnServer(server) {
            try {
                action(server)
                future.complete(Unit)
            } catch (error: Throwable) {
                future.completeExceptionally(error)
            }
        }
        return future
    }

    private fun seconds(value: Double): Long = (value * 1e9).toLong()

    private fun format(value: Double): String = if (value == Math.floor(value)) value.toLong().toString() else value.toString()

    private fun message(error: Throwable): String = error.message ?: error.javaClass.simpleName

    private fun abort(reason: String, status: CaseStatus, quitting: Boolean = false) {
        recording = false
        lastError = reason
        val state = scheduledState()
        if (state != null && step != Step.FINISH && state.stopStatus == null) state.error = reason
        if (step == Step.WARM_UP || step == Step.MEASURE || step == Step.WAIT_BUILT || step == Step.RUN_SETUP) {
            val _ = runCatching { cleanupCase(System.nanoTime()) }
            val _ = runCatching { serverTask?.get(5, TimeUnit.SECONDS) }
        }
        finish(reason, status, quitting)
    }

    private fun finish(aborted: String?, abortStatus: CaseStatus = CaseStatus.FAILED, quitting: Boolean = false) {
        active = false
        posing = false
        GpuTimer.samples = null
        val restore = snapshot
        snapshot = null
        if (restore != null) {
            runCatching { VideoSettings.restore(restore) }.onFailure { MineBench.LOGGER.error("Couldn't restore video settings", it) }
            val _ = runCatching { VideoSettings.save() }
        }
        for (state in states) {
            val _ = runCatching { state.metrics.close() }
        }
        val result = buildResult(aborted, abortStatus)
        for (case in result.cases) {
            val state = states.firstOrNull { it.case.id == case.id } ?: continue
            if (!state.reported) {
                state.reported = true
                reports += Events.caseFinished(suite.id, case)
            }
        }
        states = emptyList()
        if (quitting) {
            val name = save(result)
            done(name, aborted)
            Events.suiteFinished(suite.id, name, aborted, reports.toList())
            return
        }
        saving = true
        publishStatus()
        if (Platform.inWorld) {
            val _ = runCatching { Platform.leaveWorld() }
        }
        Platform.setScreen(Platform.titleScreen())
        CompletableFuture.supplyAsync { save(result) }.thenAccept { name ->
            Platform.executeOnClient {
                saving = false
                done(name, aborted)
                Events.suiteFinished(suite.id, name, aborted, reports.toList())
                if (options.headless) Platform.quit() else Platform.setScreen(ResultsScreen(Platform.titleScreen(), name))
            }
        }
    }

    private fun save(result: BenchmarkResult): String? {
        OptionsBackup.clear()
        return runCatching { ResultStore.write(result) }.onFailure { MineBench.LOGGER.error("Couldn't save the results", it) }.getOrNull()
    }

    private fun done(name: String?, aborted: String?) {
        lastResultName = name
        BenchmarkStatus.update(BenchmarkPhase.IDLE)
        publishStatus()
        MineBench.LOGGER.info("MineBench finished{}; results in {}", if (aborted != null) " early ($aborted)" else "", name)
    }

    private fun report(state: CaseState) {
        if (state.reported || !state.finished) return
        state.reported = true
        reports += Events.caseFinished(suite.id, caseResult(state, null, CaseStatus.FAILED))
    }

    private fun caseResult(state: CaseState, aborted: String?, abortStatus: CaseStatus): CaseResult {
        val case = state.case
        return CaseResult(
            id = case.id,
            name = case.name,
            mode = Suites.modeId(case.scene),
            status = state.status(aborted, abortStatus),
            reason = state.reason,
            metricInfo = state.metrics.infos,
            runs = state.runs.toList(),
            timing = state.timing,
            settings = case.settings?.let { VideoSettings.describeCase(it) }.orEmpty(),
            messages = synchronized(state.messages) { state.messages.toList() },
            notes = synchronized(state.notes) { LinkedHashMap(state.notes) },
        )
    }

    private fun buildResult(aborted: String?, abortStatus: CaseStatus): BenchmarkResult {
        val results = states.filter { it.included }.map { caseResult(it, aborted, abortStatus) }
        val gpu = gpu
        val hostInfo = runCatching { host?.get(10, TimeUnit.SECONDS) }.getOrNull().orEmpty()
        val system = SystemInfo.report(hostInfo, gpu, vram?.getNow(null) ?: SystemInfo.glVram(), refreshRate, GpuTimer.supported, Spark.available, Suites.modInfo())
        return BenchmarkResult(
            mineBenchVersion = MineBench.VERSION,
            minecraftVersion = Platform.minecraftVersion,
            startedAt = startedAt,
            finishedAt = Instant.now().toString(),
            suiteId = suite.id,
            suiteName = suite.name,
            settingsMode = if (options.preset) "preset" else "own",
            warmUpSeconds = options.warmUpSeconds,
            measureSeconds = options.measureSeconds,
            repeats = options.repeats,
            renderDistance = VideoSettings.renderDistance,
            windowWidth = Platform.windowWidth,
            windowHeight = Platform.windowHeight,
            system = system,
            videoSettings = runCatching { VideoSettings.describe() }.getOrDefault(emptyMap()),
            mods = SystemInfo.mods(),
            warnings = globalWarnings,
            cases = results,
            aborted = aborted,
            referenceCase = suite.referenceCase,
        )
    }

    private class Plan(val suite: BenchmarkSuite, val options: RunOptions, val scenes: SceneLibrary)
}
