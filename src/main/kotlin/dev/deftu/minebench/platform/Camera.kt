package dev.deftu.minebench.platform

import dev.deftu.minebench.core.CameraPose
//? if >=1.21
import net.minecraft.world.phys.Vec3

object Camera {
    fun apply(pose: CameraPose) {
        val player = Platform.mc.player ?: return
        //? if >=1.21 {
        val y = pose.y - player.eyeHeight
        if (player.x != pose.x || player.y != y || player.z != pose.z) player.setPos(pose.x, y, pose.z)
        player.xo = pose.x
        player.yo = y
        player.zo = pose.z
        player.xOld = pose.x
        player.yOld = y
        player.zOld = pose.z
        player.setYRot(pose.yaw)
        player.setXRot(pose.pitch)
        player.yRotO = pose.yaw
        player.xRotO = pose.pitch
        player.yHeadRot = pose.yaw
        player.yHeadRotO = pose.yaw
        player.deltaMovement = Vec3.ZERO
        //?} else {
        /*val y = pose.y - player.getEyeHeight()
        if (player.x != pose.x || player.y != y || player.z != pose.z) player.setPosition(pose.x, y, pose.z)
        player.prevX = pose.x
        player.prevY = y
        player.prevZ = pose.z
        player.lastX = pose.x
        player.lastY = y
        player.lastZ = pose.z
        player.yaw = pose.yaw
        player.pitch = pose.pitch
        player.lastYaw = pose.yaw
        player.lastPitch = pose.pitch
        player.velocityX = 0.0
        player.velocityY = 0.0
        player.velocityZ = 0.0
        *///?}
    }
}
