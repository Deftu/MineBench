package dev.deftu.minebench.platform

//? if >=1.21 {
import net.minecraft.client.CloudStatus
import net.minecraft.client.OptionInstance
import net.minecraft.client.PrioritizeChunkUpdates
//?} else {
/*import org.lwjgl.opengl.Display
*///?}
import dev.deftu.minebench.api.CaseSettings
import dev.deftu.minebench.api.GraphicsLevel
//? if >=1.21.11 {
import net.minecraft.server.level.ParticleStatus
//?} else if >=1.21 {
/*import net.minecraft.client.ParticleStatus
*///?}
//? if >=1.21.11 {
import net.minecraft.client.GraphicsPreset
import net.minecraft.client.InactivityFpsLimit
//?} else if >=1.21 {
/*import net.minecraft.client.GraphicsStatus
*///?}

object VideoSettings {
    const val PRESET_RENDER_DISTANCE = 12
    const val PRESET_WIDTH = 1920
    const val PRESET_HEIGHT = 1080
    const val UNLIMITED_FPS = 260

    private val options
        get() = Platform.mc.options

    //? if >=1.21 {
    // A knob only gets back values it read itself.
    @Suppress("UNCHECKED_CAST")
    private fun <T : Any> knob(id: String, option: OptionInstance<T>) = Knob(id, { option.get() }, { option.set(it as T) })

    private fun simulationDistance() = knob("simulationDistance", options.simulationDistance())
    private fun biomeBlend() = knob("biomeBlend", options.biomeBlendRadius())
    private fun entityDistance() = knob("entityDistance", options.entityDistanceScaling())
    private fun chunkUpdates() = knob("prioritizeChunkUpdates", options.prioritizeChunkUpdates())

    //?}
    //? if >=1.21.11
    private fun inactivityLimit() = knob("inactivityFpsLimit", options.inactivityFpsLimit())

    //? if >=1.21 {
    private fun vsync() = knob("vsync", options.enableVsync())
    private fun maxFps() = knob("maxFps", options.framerateLimit())
    private fun clouds() = knob("clouds", options.cloudStatus())
    private fun renderDistance() = knob("renderDistance", options.renderDistance())
    private fun ambientOcclusion() = knob("ambientOcclusion", options.ambientOcclusion())
    private fun entityShadows() = knob("entityShadows", options.entityShadows())
    private fun particles() = knob("particles", options.particles())
    private fun fov() = knob("fov", options.fov())

    //?} else {
    /*private fun vsync() = Knob("vsync", { options.vsync }, {
        options.vsync = it as Boolean
        Display.setVSyncEnabled(options.vsync)
    })
    private fun maxFps() = Knob("maxFps", { options.fpsLimit }, { options.fpsLimit = it as Int })
    private fun clouds() = Knob("clouds", { options.cloudRenderMode }, { options.cloudRenderMode = it as Int })
    private fun renderDistance() = Knob("renderDistance", { options.viewDistance }, { options.viewDistance = it as Int })
    private fun ambientOcclusion() = Knob("ambientOcclusion", { options.ambientOcclusion }, { options.ambientOcclusion = it as Int })
    private fun entityShadows() = Knob("entityShadows", { options.entityShadows }, { options.entityShadows = it as Boolean })
    private fun particles() = Knob("particles", { options.particles }, { options.particles = it as Int })
    private fun fov() = Knob("fov", { options.fov }, { options.fov = it as Float })
    *///?}
    //? if >=1.21.11 {
    private fun graphics() = knob("graphicsPreset", options.graphicsPreset())
    //?} else if >=1.21 {
    /*private fun graphics() = knob("graphicsMode", options.graphicsMode())
    *///?} else {
    /*private fun graphics() = Knob("fancyGraphics", { options.fancyGraphics }, { options.fancyGraphics = it as Boolean })
    *///?}

    private fun graphicsValue(level: GraphicsLevel): Any =
        //? if >=1.21.11 {
        GraphicsPreset.valueOf(level.name)
        //?} else if >=1.21 {
        /*GraphicsStatus.valueOf(level.name)
        *///?} else {
        /*level != GraphicsLevel.FAST
        *///?}

    // Picking a graphics preset on 1.21.11+ also rewrites these, so they're saved with it to be put back.
    private fun presetSideEffects(): List<Knob> = listOf(
        //? if >=1.21.11 {
        knob("cloudRange", options.cloudRange()),
        knob("cutoutLeaves", options.cutoutLeaves()),
        knob("improvedTransparency", options.improvedTransparency()),
        knob("maxAnisotropyBit", options.maxAnisotropyBit()),
        knob("menuBackgroundBlurriness", options.menuBackgroundBlurriness()),
        knob("mipmapLevels", options.mipmapLevels()),
        knob("textureFiltering", options.textureFiltering()),
        knob("weatherRadius", options.weatherRadius()),
        //?}
        //? if >=26.4
        /*knob("improvedFog", options.improvedFog()),*/
        //? if >=1.21 {
        renderDistance(),
        simulationDistance(),
        biomeBlend(),
        chunkUpdates(),
        ambientOcclusion(),
        clouds(),
        particles(),
        entityShadows(),
        entityDistance(),
        //?}
    )

    private fun snapshot(changes: List<Pair<Knob, Any>>): List<Pair<Knob, Any>> {
        val values = changes.map { it.first to it.first.read() }
        if (changes.none { it.first.id == graphics().id }) return values
        val changed = changes.mapTo(HashSet()) { it.first.id }
        return values + presetSideEffects().filter { it.id !in changed }.map { it to it.read() }
    }

    private fun fixedChanges(): List<Pair<Knob, Any>> = listOf(
        vsync() to false,
        maxFps() to UNLIMITED_FPS,
        //? if >=1.21 {
        clouds() to CloudStatus.OFF,
        //?} else {
        /*clouds() to 0,
        *///?}
        //? if >=1.21.11
        inactivityLimit() to InactivityFpsLimit.MINIMIZED,
    )

    private fun presetChanges(): List<Pair<Knob, Any>> = listOf(
        //? if >=1.21.11 {
        graphics() to GraphicsPreset.FANCY,
        //?} else if >=1.21 {
        /*graphics() to GraphicsStatus.FANCY,
        *///?} else {
        /*graphics() to true,
        *///?}
        renderDistance() to PRESET_RENDER_DISTANCE,
        entityShadows() to true,
        //? if >=1.21 {
        simulationDistance() to PRESET_RENDER_DISTANCE,
        ambientOcclusion() to true,
        biomeBlend() to 2,
        particles() to ParticleStatus.ALL,
        entityDistance() to 1.0,
        fov() to 70,
        chunkUpdates() to PrioritizeChunkUpdates.NONE,
        //?} else {
        /*ambientOcclusion() to 2,
        particles() to 0,
        fov() to 70f,
        *///?}
    )

    fun describe(): Map<String, String> = linkedMapOf<String, Any?>(
        //? if >=1.21.11 {
        "graphicsPreset" to options.graphicsPreset().get(),
        "cutoutLeaves" to options.cutoutLeaves().get(),
        "improvedTransparency" to options.improvedTransparency().get(),
        "weatherRadius" to options.weatherRadius().get(),
        "vignette" to options.vignette().get(),
        "chunkSectionFadeInTime" to options.chunkSectionFadeInTime().get(),
        "textureFiltering" to options.textureFiltering().get(),
        "maxAnisotropyBit" to options.maxAnisotropyBit().get(),
        "inactivityFpsLimit" to options.inactivityFpsLimit().get(),
        //?} else if >=1.21 {
        /*"graphicsMode" to options.graphicsMode().get(),
        *///?}
        //? if >=1.21 {
        "renderDistance" to options.renderDistance().get(),
        "simulationDistance" to options.simulationDistance().get(),
        "maxFps" to options.framerateLimit().get(),
        "vsync" to options.enableVsync().get(),
        "clouds" to options.cloudStatus().get(),
        "ambientOcclusion" to options.ambientOcclusion().get(),
        "mipmapLevels" to options.mipmapLevels().get(),
        "biomeBlend" to options.biomeBlendRadius().get(),
        "entityShadows" to options.entityShadows().get(),
        "entityDistance" to options.entityDistanceScaling().get(),
        "particles" to options.particles().get(),
        "prioritizeChunkUpdates" to options.prioritizeChunkUpdates().get(),
        "fov" to options.fov().get(),
        "gamma" to options.gamma().get(),
        "guiScale" to options.guiScale().get(),
        "fullscreen" to options.fullscreen().get(),
        //?} else {
        /*"renderDistance" to options.viewDistance,
        "maxFps" to options.fpsLimit,
        "vsync" to options.vsync,
        "fancyGraphics" to options.fancyGraphics,
        "clouds" to options.cloudRenderMode,
        "ambientOcclusion" to options.ambientOcclusion,
        "mipmapLevels" to options.mipmapLevels,
        "entityShadows" to options.entityShadows,
        "particles" to options.particles,
        "useVbo" to options.useVbo,
        "fboEnable" to options.fboEnable,
        "fov" to options.fov,
        "gamma" to options.gamma,
        "guiScale" to options.guiScale,
        "fullscreen" to options.fullscreen,
        *///?}
    ).mapValues { it.value.toString() }

    val renderDistance: Int
        //? if >=1.21 {
        get() = options.renderDistance().get()
        //?} else {
        /*get() = options.viewDistance
        *///?}

    private var hudHidden: Boolean
        //? if >=26.2 {
        get() = Platform.mc.gui.hud.isHidden
        set(value) {
            if (Platform.mc.gui.hud.isHidden != value) Platform.mc.gui.hud.toggle()
        }
        //?} else {
        /*get() = options.hideGui
        set(value) {
            options.hideGui = value
        }
        *///?}

    private var pauseOnLostFocus: Boolean
        //? if >=1.21 {
        get() = options.pauseOnLostFocus
        set(value) {
            options.pauseOnLostFocus = value
        }
        //?} else {
        /*get() = options.pauseOnUnfocus
        set(value) {
            options.pauseOnUnfocus = value
        }
        *///?}

    private fun afterChanges() {
        //? if <1.21
        /*Platform.mc.levelRenderer?.allChanged()*/
    }

    fun apply(preset: Boolean): SettingsSnapshot {
        val changes = if (preset) presetChanges() + fixedChanges() else fixedChanges()
        val snapshot = SettingsSnapshot(snapshot(changes), hudHidden, pauseOnLostFocus, Platform.windowWidth, Platform.windowHeight)
        for ((knob, value) in changes) knob.write(value)
        hudHidden = true
        pauseOnLostFocus = false
        if (preset) Platform.setWindowSize(PRESET_WIDTH, PRESET_HEIGHT)
        afterChanges()
        return snapshot
    }

    fun applyCase(settings: CaseSettings): List<Pair<Knob, Any>> {
        val changes = ArrayList<Pair<Knob, Any>>()
        settings.graphics?.let { changes += graphics() to graphicsValue(it) }
        settings.renderDistance?.let { changes += renderDistance() to it }
        //? if >=1.21
        settings.simulationDistance?.let { changes += simulationDistance() to it }
        val previous = snapshot(changes)
        for ((knob, value) in changes) knob.write(value)
        if (changes.isNotEmpty()) afterChanges()
        return previous
    }

    fun restoreCase(values: List<Pair<Knob, Any>>) {
        restoreKnobs(values)
        if (values.isNotEmpty()) afterChanges()
    }

    fun describeCase(settings: CaseSettings): Map<String, String> = linkedMapOf<String, Any?>(
        "graphics" to settings.graphics?.name?.lowercase(),
        "renderDistance" to settings.renderDistance,
        "simulationDistance" to settings.simulationDistance,
    ).filterValues { it != null }.mapValues { it.value.toString() }

    private fun restoreKnobs(values: List<Pair<Knob, Any>>) {
        for ((knob, value) in values.asReversed()) {
            val _ = runCatching { knob.write(value) }
        }
    }

    fun restore(snapshot: SettingsSnapshot) {
        restoreKnobs(snapshot.values)
        hudHidden = snapshot.hudHidden
        pauseOnLostFocus = snapshot.pauseOnLostFocus
        if (Platform.windowWidth != snapshot.windowWidth || Platform.windowHeight != snapshot.windowHeight) {
            Platform.setWindowSize(snapshot.windowWidth, snapshot.windowHeight)
        }
        afterChanges()
    }

    fun save() {
        options.save()
    }
}
