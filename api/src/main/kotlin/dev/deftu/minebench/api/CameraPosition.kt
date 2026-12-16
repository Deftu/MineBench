package dev.deftu.minebench.api

/** A camera position. Yaw and pitch are in degrees, Minecraft convention. */
public class CameraPosition(
    public val x: Double,
    public val y: Double,
    public val z: Double,
    public val yaw: Float,
    public val pitch: Float,
)
