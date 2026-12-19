package dev.deftu.minebench.suite

import dev.deftu.minebench.core.CameraPose
import dev.deftu.minebench.core.FlightPath
import dev.deftu.minebench.core.Json
import dev.deftu.minebench.core.Keyframe

class SceneLibrary(
    val staticPose: CameraPose,
    val skyPose: CameraPose,
    val paths: List<FlightPath>,
) {
    fun path(id: String?): FlightPath = if (id == null) paths.first() else paths.firstOrNull { it.id == id } ?: throw IllegalArgumentException("No flight path called $id")

    companion object {
        // The scene file is bundled with the mod, so its layout is known.
        @Suppress("UNCHECKED_CAST")
        fun parse(text: String): SceneLibrary {
            val root = Json.parse(text) as Map<String, Any?>
            val paths = (root["flightPaths"] as List<Map<String, Any?>>).map { path ->
                val frames = (path["keyframes"] as List<List<Double>>).map { k -> Keyframe(k[0], k[1], k[2], k[3], k[4], k[5]) }
                FlightPath(path["id"] as String, path["name"] as String, frames)
            }
            return SceneLibrary(pose(root["static"]), pose(root["sky"]), paths)
        }

        // The scene file is bundled with the mod, so its layout is known.
        @Suppress("UNCHECKED_CAST")
        private fun pose(value: Any?): CameraPose {
            val v = value as List<Double>
            return CameraPose().set(v[0], v[1], v[2], v[3].toFloat(), v[4].toFloat())
        }
    }
}
