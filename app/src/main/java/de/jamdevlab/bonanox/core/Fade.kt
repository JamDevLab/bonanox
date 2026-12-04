package de.jamdevlab.bonanox.core

import kotlin.math.roundToInt

/**
 * Volume fade-out curve.
 *
 * Human loudness perception is roughly logarithmic, so a linear volume ramp sounds like
 * "nothing happens, then it suddenly drops". A squared curve feels much more even.
 */
object Fade {

    /** Volume factor in [0, 1]: 1 before the fade window, 0 when the timer is due. */
    fun factor(remainingMs: Long, fadeMs: Long): Float {
        if (fadeMs <= 0) return if (remainingMs > 0) 1f else 0f
        val linear = (remainingMs.toFloat() / fadeMs).coerceIn(0f, 1f)
        return linear * linear
    }

    /**
     * Volume index for the stream, based on the [original] index the user had.
     * Never goes above [original]; reaches 0 only at the very end.
     */
    fun volumeIndex(original: Int, factor: Float): Int {
        if (original <= 0) return 0
        val index = (original * factor.coerceIn(0f, 1f)).roundToInt()
        return if (factor > 0f) index.coerceIn(1, original) else 0
    }
}
