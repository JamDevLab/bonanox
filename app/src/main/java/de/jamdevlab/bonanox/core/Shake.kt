package de.jamdevlab.bonanox.core

import kotlin.math.sqrt

/**
 * Detects a deliberate shake from raw accelerometer values (m/s²).
 *
 * A shake = at least [peaksNeeded] strong peaks within [windowMs]. Requiring several peaks filters out
 * single bumps such as turning over in bed or putting the phone down.
 */
class ShakeDetector(
    private val thresholdG: Float = 2.3f,
    private val peaksNeeded: Int = 3,
    private val windowMs: Long = 1_200,
    private val minPeakGapMs: Long = 120,
    private val cooldownMs: Long = 2_000,
) {
    private val peaks = ArrayDeque<Long>()
    private var lastShakeAt = Long.MIN_VALUE / 2

    /** Feed one sensor sample; returns true exactly once per detected shake. */
    fun onSample(timeMs: Long, x: Float, y: Float, z: Float): Boolean {
        if (timeMs - lastShakeAt < cooldownMs) return false
        val g = sqrt(x * x + y * y + z * z) / EARTH_GRAVITY
        if (g < thresholdG) return false
        if (peaks.isNotEmpty() && timeMs - peaks.last() < minPeakGapMs) return false
        peaks.addLast(timeMs)
        while (peaks.isNotEmpty() && timeMs - peaks.first() > windowMs) peaks.removeFirst()
        if (peaks.size >= peaksNeeded) {
            peaks.clear()
            lastShakeAt = timeMs
            return true
        }
        return false
    }

    private companion object {
        const val EARTH_GRAVITY = 9.81f
    }
}
