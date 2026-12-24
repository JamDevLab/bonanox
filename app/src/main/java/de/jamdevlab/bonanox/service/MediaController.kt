package de.jamdevlab.bonanox.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.SystemClock
import android.view.KeyEvent
import kotlinx.coroutines.delay

/** Pauses other apps' playback and controls the music volume for the fade-out. */
class MediaController(context: Context) {

    private val audio = context.getSystemService(AudioManager::class.java)

    val musicVolume: Int get() = audio.getStreamVolume(AudioManager.STREAM_MUSIC)

    fun setMusicVolume(index: Int) {
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, index, 0)
    }

    val isPlaying: Boolean get() = audio.isMusicActive

    /**
     * Two complementary ways to stop playback, neither needs a permission:
     * 1. Request permanent audio focus. Well-behaved players pause when they lose focus permanently
     *    and do NOT resume on their own afterwards (unlike after a transient loss).
     * 2. Send a "pause" media key, which the system routes to the active media session.
     *    This catches players that ignore audio focus.
     */
    suspend fun pausePlayback() {
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setOnAudioFocusChangeListener { }
            .build()
        audio.requestAudioFocus(request)
        try {
            sendPauseKey()
            delay(1_000)
            // Some players need a second nudge (e.g. while buffering).
            if (audio.isMusicActive) sendPauseKey()
            delay(300)
        } finally {
            // Also when a new timer cancels this.
            audio.abandonAudioFocusRequest(request)
        }
    }

    private fun sendPauseKey() {
        val now = SystemClock.uptimeMillis()
        audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0))
        audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0))
    }
}
