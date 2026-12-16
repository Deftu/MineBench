package dev.deftu.minebench.api

public enum class SceneMode {
    /** The camera flies a path over varied terrain, driven by elapsed time. */
    FLIGHT,
    /** The camera stands still, looking at the busiest view of the world. */
    STATIC_TERRAIN,
    /** The camera looks straight up into an empty, cloudless sky: the fixed cost of a frame. */
    SKY,
    /** The camera stands still at a position the case picks. */
    FIXED,
}
