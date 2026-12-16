package dev.deftu.minebench.api

/**
 * One measured configuration. For every repeat, MineBench calls [setup] before the warm-up, polls
 * [isReady] during it, calls [onFrame] each frame of the timed run, and calls [cleanup] at the end,
 * all on the client thread. [cleanup] also runs when the run fails, the case stops itself or the
 * player leaves part-way, so put back whatever [setup] changed.
 *
 * A case that can't run on this machine returns [Availability.unavailable] from [availability].
 * It is then skipped and listed in the results with that reason.
 */
public interface BenchmarkCase {
    /** Id unique within the suite. */
    public val id: String
    public val name: String
    public val scene: Scene

    /** Warm-up, timed run and repeat overrides. */
    public val timing: CaseTiming
        get() = CaseTiming.DEFAULT

    /** Video settings this case needs, or null to keep the run's settings. */
    public val settings: CaseSettings?
        get() = null

    /** Ids of mods this case needs. A case missing one is listed as unavailable. */
    public val requiredMods: Set<String>
        get() = emptySet()

    /** Whether this case can run now. Checked once, before the suite starts. */
    public fun availability(): Availability = Availability.available()

    public fun setup(context: CaseContext) {}

    /**
     * Whether the case is ready to be measured, for example once a mod finished compiling its
     * shaders. Polled every frame of the warm-up until it returns true, then not again for this
     * repeat. The timed run starts once the warm-up has run its full time and
     * [CaseTiming.settleSeconds] have passed since the first true. If it stays false for
     * [CaseTiming.readyTimeoutSeconds], the case fails with a reason.
     */
    public fun isReady(context: CaseContext): Boolean = true

    /**
     * Called once per frame of the timed run, on the render thread, after the frame is drawn and
     * before it's shown. Its time counts toward the frame.
     *
     * It may read game state, record metrics and call [CaseContext.skip] or [CaseContext.fail].
     * It must not allocate, block, change the world or settings, or open screens: any of those
     * skews the numbers it's part of.
     */
    public fun onFrame(context: CaseContext) {}

    public fun cleanup(context: CaseContext) {}

    public companion object {
        @JvmStatic
        public fun builder(id: String, name: String): Builder = Builder(id, name)
    }

    public class Builder internal constructor(private val id: String, private val name: String) {
        private var scene: Scene = Scene.flight()
        private var timing = CaseTiming.DEFAULT
        private var settings: CaseSettings? = null
        private val requiredMods = LinkedHashSet<String>()
        private var availability = AvailabilityCheck { Availability.available() }
        private var setup: CaseCallback = CaseCallback { }
        private var ready = ReadyCheck { true }
        private var frame: CaseCallback? = null
        private var cleanup: CaseCallback = CaseCallback { }

        /** Sets the scene. Defaults to the default flight path. */
        public fun scene(scene: Scene): Builder = apply { this.scene = scene }

        public fun timing(timing: CaseTiming): Builder = apply { this.timing = timing }

        public fun settings(settings: CaseSettings): Builder = apply { this.settings = settings }

        public fun requiresMod(modId: String): Builder = apply { requiredMods += modId }

        public fun availability(check: AvailabilityCheck): Builder = apply { availability = check }

        public fun setup(callback: CaseCallback): Builder = apply { setup = callback }

        /** See [BenchmarkCase.isReady]. */
        public fun ready(check: ReadyCheck): Builder = apply { ready = check }

        /** See [BenchmarkCase.onFrame]. */
        public fun onFrame(callback: CaseCallback): Builder = apply { frame = callback }

        public fun cleanup(callback: CaseCallback): Builder = apply { cleanup = callback }

        public fun build(): BenchmarkCase {
            val id = id
            val name = name
            val scene = scene
            val timing = timing
            val settings = settings
            val requiredMods = requiredMods.toSet()
            val availability = availability
            val setup = setup
            val ready = ready
            val frame = frame
            val cleanup = cleanup
            return object : BenchmarkCase {
                override val id: String = id
                override val name: String = name
                override val scene: Scene = scene
                override val timing: CaseTiming = timing
                override val settings: CaseSettings? = settings
                override val requiredMods: Set<String> = requiredMods
                override fun availability(): Availability = availability.check()
                override fun setup(context: CaseContext) = setup.run(context)
                override fun isReady(context: CaseContext): Boolean = ready.isReady(context)
                override fun onFrame(context: CaseContext) {
                    frame?.run(context)
                }
                override fun cleanup(context: CaseContext) = cleanup.run(context)
            }
        }
    }
}
