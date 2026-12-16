package dev.deftu.minebench.api

/**
 * A camera path for [Scene.path]. The camera moves through the keyframes on a smooth curve,
 * driven by time since the timed run started, and holds the last one after the path ends.
 */
public class CameraPath private constructor(keyframes: List<Keyframe>) {
    /** The keyframes, sorted by time. */
    public val keyframes: List<Keyframe> = keyframes.sortedBy { it.seconds }

    init {
        require(this.keyframes.size >= 2) { "A camera path needs at least two keyframes" }
        for (i in 1 until this.keyframes.size) {
            require(this.keyframes[i].seconds > this.keyframes[i - 1].seconds) { "A camera path has two keyframes at ${this.keyframes[i].seconds}s" }
        }
    }

    /** Where the camera is [seconds] after the path starts. */
    public class Keyframe(public val seconds: Double, public val position: CameraPosition)

    public companion object {
        @JvmStatic
        public fun builder(): Builder = Builder()
    }

    public class Builder internal constructor() {
        private val keyframes = mutableListOf<Keyframe>()

        public fun keyframe(seconds: Double, position: CameraPosition): Builder = apply { keyframes += Keyframe(seconds, position) }

        public fun keyframe(seconds: Double, x: Double, y: Double, z: Double, yaw: Float, pitch: Float): Builder =
            keyframe(seconds, CameraPosition(x, y, z, yaw, pitch))

        public fun build(): CameraPath = CameraPath(keyframes.toList())
    }
}
