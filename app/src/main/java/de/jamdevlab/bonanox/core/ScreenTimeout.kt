package de.jamdevlab.bonanox.core

/** Values for the screen-timeout trick (see ScreenLocker). */
object ScreenTimeout {

    /** What the app writes to turn the screen off soon; Android clamps it to the device minimum. */
    const val SHORT_MS = 1_000

    /** Android's factory default, used when the real original is unknown. */
    const val DEFAULT_MS = 30_000

    /** No settings screen offers less than this, so anything shorter was left behind by the trick itself. */
    private const val MIN_REAL_MS = 5_000

    /**
     * The timeout to save before shortening it. If the app was killed while the timeout was short
     * (update, force stop), the system still holds the short value; saving that would make it permanent.
     */
    fun originalToSave(current: Int): Int = if (current < MIN_REAL_MS) DEFAULT_MS else current
}
