package de.jamdevlab.bonanox.lock

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.provider.Settings
import android.view.View
import android.view.WindowManager

/**
 * Black full-screen layer over other apps ("display over other apps" permission) that darkens the
 * screen during the fade. It never takes touches and never keeps the screen on.
 */
class ScreenOverlay(private val context: Context) {

    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var view: View? = null
    private val params = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    )

    /**
     * Shows the see-through layer with the given opacity (0..0.8). The opacity sits on the window, not the
     * view: Android judges "can touches pass through?" by the window alpha.
     */
    fun show(alpha: Float) {
        if (!canDraw(context)) return
        params.alpha = alpha
        try {
            val v = view
            if (v == null) {
                view = View(context).apply { setBackgroundColor(Color.BLACK) }
                windowManager.addView(view, params)
            } else {
                windowManager.updateViewLayout(v, params)
            }
        } catch (_: RuntimeException) {
            // Permission revoked in the meantime: dimming is optional, so just leave it out.
            view = null
        }
    }

    fun hide() {
        view?.let { runCatching { windowManager.removeView(it) } }
        view = null
    }

    companion object {
        fun canDraw(context: Context): Boolean = Settings.canDrawOverlays(context)

        fun permissionIntent(context: Context) =
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.fromParts("package", context.packageName, null))
    }
}
