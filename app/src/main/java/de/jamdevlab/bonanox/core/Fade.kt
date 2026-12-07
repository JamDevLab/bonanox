package de.jamdevlab.bonanox.core

import kotlin.math.roundToInt

/**
 * Volume fade-out curve.
 *
 * Human loudness perception is roughly logarithmic, so a linear volume ramp sounds like
 * "nothing happens, then it suddenly drops". A squared curve feels much more even.
 */
object Fade {

    /**
     * Strongest dimming. Android 12+ blocks touches through overlays of other apps that are more
     * opaque than 0.8, so staying at 0.8 keeps the phone usable for someone still awake.
     */
    const val MAX_DIM = 0.8f

    /** Opacity of the dim overlay for a volume [factor]: clear at the start, [MAX_DIM] at the end. */
    fun dimAlpha(factor: Float): Float = (1f - factor.coerceIn(0f, 1f)) * MAX_DIM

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
