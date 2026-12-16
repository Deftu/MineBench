package dev.deftu.minebench.api

public interface SceneContext {
    public val cameraX: Double

    public val cameraY: Double

    public val cameraZ: Double

    /** Camera yaw at the start of the case, in degrees, Minecraft convention. */
    public val cameraYaw: Float

    /** Camera pitch at the start of the case, in degrees, Minecraft convention. */
    public val cameraPitch: Float

    /** Seconds since the warm-up started; 0 before it. */
    public val elapsedSeconds: Double

    /**
     * Spawns an entity of [type] (a registry id such as `minecraft:zombie`, or `Zombie` on 1.8.9)
     * with no AI, no sound and no despawning. MineBench removes it when the case ends.
     */
    public fun spawnEntity(type: String, x: Double, y: Double, z: Double, yaw: Float): EntityHandle

    /**
     * Places [block] (a registry id such as `minecraft:glass`, or `glass` on 1.8.9) in its default
     * state. MineBench puts the old block back when the case ends.
     */
    public fun setBlock(x: Int, y: Int, z: Int, block: String)

    /** Runs a server command as the server, with full permissions. */
    public fun runCommand(command: String)

    /** Runs [action] on the server thread when the case ends, after spawned entities are removed. */
    public fun onCleanup(action: Runnable)
}
