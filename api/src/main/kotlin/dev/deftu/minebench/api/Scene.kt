package dev.deftu.minebench.api

/**
 * What a case shows: a built-in [mode], and optionally a [hook] that adds to the scene, for example
 * mobs walking in front of the camera. MineBench removes every entity the hook spawns through
 * [SceneContext.spawnEntity] when the case ends.
 *
 * @property mode the camera setup.
 * @property flightPath id of a bundled flight path for [SceneMode.FLIGHT], or null.
 * @property cameraPath the case's own path for [SceneMode.FLIGHT], or null.
 * @property position where the camera stands for [SceneMode.FIXED].
 * @property hook extra scene setup, or null.
 * @property timeOfDay time of day in ticks, or null for noon (6000).
 * @property weather the weather, or null for clear.
 */
public class Scene private constructor(
    public val mode: SceneMode,
    public val flightPath: String?,
    public val hook: SceneHook?,
    public val cameraPath: CameraPath?,
    public val position: CameraPosition?,
    public val timeOfDay: Int?,
    public val weather: Weather?,
) {
    public fun withHook(hook: SceneHook): Scene = Scene(mode, flightPath, hook, cameraPath, position, timeOfDay, weather)

    public fun withTime(ticks: Int): Scene {
        require(ticks in 0 until 24000) { "Time of day must be from 0 to 23999 ticks" }
        return Scene(mode, flightPath, hook, cameraPath, position, ticks, weather)
    }

    public fun withWeather(weather: Weather): Scene = Scene(mode, flightPath, hook, cameraPath, position, timeOfDay, weather)

    public companion object {
        /** Flies the bundled path named [path], or the default path when null. */
        @JvmStatic
        @JvmOverloads
        public fun flight(path: String? = null): Scene = Scene(SceneMode.FLIGHT, path, null, null, null, null, null)

        /** Flies [path] through the bundled world. */
        @JvmStatic
        public fun path(path: CameraPath): Scene = Scene(SceneMode.FLIGHT, null, null, path, null, null, null)

        /** Holds the camera at [position] in the bundled world. */
        @JvmStatic
        public fun fixed(position: CameraPosition): Scene = Scene(SceneMode.FIXED, null, null, null, position, null, null)

        @JvmStatic
        public fun fixed(x: Double, y: Double, z: Double, yaw: Float, pitch: Float): Scene = fixed(CameraPosition(x, y, z, yaw, pitch))

        @JvmStatic
        public fun staticTerrain(): Scene = Scene(SceneMode.STATIC_TERRAIN, null, null, null, null, null, null)

        @JvmStatic
        public fun sky(): Scene = Scene(SceneMode.SKY, null, null, null, null, null, null)
    }
}
