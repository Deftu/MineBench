package dev.deftu.minebench.core

enum class Warning(val id: String, val message: String) {
    FOCUS_LOST("focus_lost", "The window lost focus during the timed run."),
    VSYNC_FORCED("vsync_forced", "Frame times sit on the display refresh rate, so the driver may force VSync on."),
    INTEGRATED_GPU("integrated_gpu", "The game ran on an integrated GPU."),
    TIMEOUT("timeout", "The world took too long to finish building, so timing started anyway."),
    FRAME_BUFFER_FULL("frame_buffer_full", "More frames than MineBench can store; the last ones weren't counted."),
    UNSTABLE("unstable", "Runs of this case differ by more than 5%.");

    companion object {
        fun byId(id: String): Warning? = entries.firstOrNull { it.id == id }
    }
}
