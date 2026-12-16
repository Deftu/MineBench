package dev.deftu.minebench.core

class Spread(val median: Double, val min: Double, val max: Double) {
    val relative: Double
        get() = if (median == 0.0) 0.0 else (max - min) / median
}
