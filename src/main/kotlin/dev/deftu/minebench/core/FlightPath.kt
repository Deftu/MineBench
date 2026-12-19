package dev.deftu.minebench.core

class FlightPath(val id: String, val name: String, keyframes: List<Keyframe>) {
    private val times: DoubleArray
    private val values: Array<DoubleArray>

    init {
        require(keyframes.size >= 2) { "Flight path $id needs at least two keyframes" }
        val ordered = keyframes.sortedBy { it.time }
        times = DoubleArray(ordered.size) { ordered[it].time }
        for (i in 1 until times.size) require(times[i] > times[i - 1]) { "Flight path $id has two keyframes at ${times[i]}s" }
        val yaw = DoubleArray(ordered.size)
        yaw[0] = ordered[0].yaw
        for (i in 1 until ordered.size) {
            val delta = (ordered[i].yaw - ordered[i - 1].yaw) % 360.0
            yaw[i] = yaw[i - 1] + when {
                delta > 180.0 -> delta - 360.0
                delta < -180.0 -> delta + 360.0
                else -> delta
            }
        }
        values = arrayOf(
            DoubleArray(ordered.size) { ordered[it].x },
            DoubleArray(ordered.size) { ordered[it].y },
            DoubleArray(ordered.size) { ordered[it].z },
            yaw,
            DoubleArray(ordered.size) { ordered[it].pitch },
        )
    }

    fun sample(seconds: Double, out: CameraPose): CameraPose {
        val t = (seconds + times[0]).coerceIn(times[0], times[times.size - 1])
        var i = 0
        while (i < times.size - 2 && t >= times[i + 1]) i++
        val u = (t - times[i]) / (times[i + 1] - times[i])
        return out.set(
            spline(values[0], i, u),
            spline(values[1], i, u),
            spline(values[2], i, u),
            spline(values[3], i, u).toFloat(),
            spline(values[4], i, u).toFloat(),
        )
    }

    private fun spline(v: DoubleArray, i: Int, u: Double): Double {
        val last = v.size - 1
        val p0 = v[i]
        val p1 = v[i + 1]
        val dt = times[i + 1] - times[i]
        val m0 = tangent(v, i, last) * dt
        val m1 = tangent(v, i + 1, last) * dt
        val u2 = u * u
        val u3 = u2 * u
        return (2 * u3 - 3 * u2 + 1) * p0 + (u3 - 2 * u2 + u) * m0 + (-2 * u3 + 3 * u2) * p1 + (u3 - u2) * m1
    }

    private fun tangent(v: DoubleArray, i: Int, last: Int): Double {
        val a = if (i == 0) 0 else i - 1
        val b = if (i == last) last else i + 1
        return (v[b] - v[a]) / (times[b] - times[a])
    }
}
