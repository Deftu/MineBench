package dev.deftu.minebench.core

class CameraPose {
    var x = 0.0
    var y = 0.0
    var z = 0.0
    var yaw = 0f
    var pitch = 0f

    fun set(x: Double, y: Double, z: Double, yaw: Float, pitch: Float): CameraPose {
        this.x = x
        this.y = y
        this.z = z
        this.yaw = yaw
        this.pitch = pitch
        return this
    }
}
