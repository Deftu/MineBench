package dev.deftu.minebench.api

public interface EntityHandle {
    public val isAlive: Boolean

    /** Moves the entity. Clients interpolate the move, so calling this every tick looks smooth. */
    public fun moveTo(x: Double, y: Double, z: Double, yaw: Float)

    public fun remove()
}
