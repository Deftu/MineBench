package dev.deftu.minebench.run

import dev.deftu.minebench.api.EntityHandle
import dev.deftu.minebench.api.SceneContext
import dev.deftu.minebench.api.SceneHook
import dev.deftu.minebench.core.CameraPose
import dev.deftu.minebench.platform.Platform
import dev.deftu.minebench.platform.SceneBlock
import dev.deftu.minebench.platform.SceneEntity
import net.minecraft.server.MinecraftServer
import java.util.function.DoubleSupplier

class RunSceneContext(private val server: MinecraftServer, start: CameraPose, val hook: SceneHook, private val clock: DoubleSupplier) : SceneContext {
    override val cameraX = start.x
    override val cameraY = start.y
    override val cameraZ = start.z
    override val cameraYaw = start.yaw
    override val cameraPitch = start.pitch

    private val spawned = ArrayList<SceneEntity>()
    private val blocks = ArrayList<SceneBlock>()
    private val cleanups = ArrayList<Runnable>()

    override val elapsedSeconds: Double
        get() = clock.asDouble

    override fun spawnEntity(type: String, x: Double, y: Double, z: Double, yaw: Float): EntityHandle =
        SceneEntity.spawn(server, type, x, y, z, yaw).also { spawned += it }

    override fun setBlock(x: Int, y: Int, z: Int, block: String) {
        blocks += SceneBlock.place(server, x, y, z, block)
    }

    override fun runCommand(command: String) = Platform.runCommand(server, command)

    override fun onCleanup(action: Runnable) {
        cleanups += action
    }

    fun cleanup() {
        for (entity in spawned) if (entity.isAlive) entity.remove()
        spawned.clear()
        for (block in blocks.asReversed()) {
            val _ = runCatching { block.restore() }
        }
        blocks.clear()
        for (action in cleanups) action.run()
        cleanups.clear()
    }
}
