package de.jamdevlab.bonanox.lock

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.edit
import de.jamdevlab.bonanox.LockMethod
import de.jamdevlab.bonanox.core.ScreenTimeout

/** Device admin fallback. Only requests the "force-lock" policy (see res/xml/device_admin.xml). */
class LockAdminReceiver : DeviceAdminReceiver()

object ScreenLocker {

    /**
     * Shortest screen timeout we ask for. Android clamps it to the device minimum
     * (usually 10–15 s), so the screen goes dark a few seconds after the timer ends.
     */
    private const val SHORT_TIMEOUT_MS = ScreenTimeout.SHORT_MS

    fun adminComponent(context: Context) = ComponentName(context, LockAdminReceiver::class.java)

    fun canWriteSettings(context: Context): Boolean = Settings.System.canWrite(context)

    fun isAdminActive(context: Context): Boolean =
        context.getSystemService(DevicePolicyManager::class.java).isAdminActive(adminComponent(context))

    fun isReady(context: Context, method: LockMethod): Boolean = when (method) {
        LockMethod.SCREEN_TIMEOUT -> canWriteSettings(context)
        LockMethod.DEVICE_ADMIN -> isAdminActive(context)
    }

    fun isScreenOn(context: Context): Boolean = context.getSystemService(PowerManager::class.java).isInteractive

    /**
     * Device admin: locks immediately. Side effect: Android then requires PIN/pattern once
     * ("strong auth"), fingerprint and face unlock are not accepted for the next unlock.
     */
    fun lockNowWithAdmin(context: Context): Boolean {
        if (!isAdminActive(context)) return false
        context.getSystemService(DevicePolicyManager::class.java).lockNow()
        return true
    }

    /**
     * Screen-timeout trick: temporarily set the system screen timeout to the minimum. The screen then
     * turns off on its own, exactly as if the phone was left lying around, so the normal lock applies
     * and biometric unlock keeps working. The caller must call [restoreTimeout] once the screen is off.
     *
     * The original value is persisted first, so it can be restored even if the app gets killed meanwhile.
     */
    fun shortenTimeout(context: Context): Boolean {
        if (!canWriteSettings(context)) return false
        val resolver = context.contentResolver
        val prefs = prefs(context)
        if (!prefs.contains(KEY_ORIGINAL_TIMEOUT)) {
            val current = Settings.System.getInt(resolver, Settings.System.SCREEN_OFF_TIMEOUT, ScreenTimeout.DEFAULT_MS)
            prefs.edit(commit = true) { putInt(KEY_ORIGINAL_TIMEOUT, ScreenTimeout.originalToSave(current)) }
        }
        return Settings.System.putInt(resolver, Settings.System.SCREEN_OFF_TIMEOUT, SHORT_TIMEOUT_MS)
    }

    /**
     * Puts the user's screen timeout back. Safe to call any time. With nothing pending it only repairs
     * a short timeout left behind when the app was killed mid-lock (older versions, reinstall).
     */
    fun restoreTimeout(context: Context) {
        val prefs = prefs(context)
        if (!prefs.contains(KEY_ORIGINAL_TIMEOUT)) {
            repairLeftover(context)
            return
        }
        val original = prefs.getInt(KEY_ORIGINAL_TIMEOUT, ScreenTimeout.DEFAULT_MS)
        // Without the permission keep the saved value, so a later call can still put it back.
        if (!canWriteSettings(context)) return
        Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, original)
        prefs.edit { remove(KEY_ORIGINAL_TIMEOUT) }
    }

    private fun repairLeftover(context: Context) {
        if (!canWriteSettings(context)) return
        val resolver = context.contentResolver
        val current = Settings.System.getInt(resolver, Settings.System.SCREEN_OFF_TIMEOUT, ScreenTimeout.DEFAULT_MS)
        val fixed = ScreenTimeout.originalToSave(current)
        if (fixed != current) Settings.System.putInt(resolver, Settings.System.SCREEN_OFF_TIMEOUT, fixed)
    }

    fun writeSettingsIntent(context: Context) =
        Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.fromParts("package", context.packageName, null))

    fun requestAdminIntent(context: Context, explanation: String) =
        Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent(context))
            .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, explanation)

    fun removeAdmin(context: Context) {
        context.getSystemService(DevicePolicyManager::class.java).removeActiveAdmin(adminComponent(context))
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("lock", Context.MODE_PRIVATE)

    private const val KEY_ORIGINAL_TIMEOUT = "original_screen_timeout"
}
