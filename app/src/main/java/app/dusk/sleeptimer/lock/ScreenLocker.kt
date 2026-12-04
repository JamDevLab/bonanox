package app.dusk.sleeptimer.lock

import android.accessibilityservice.AccessibilityService
import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import app.dusk.sleeptimer.LockMethod

/**
 * Accessibility service whose only job is to press the "virtual power button".
 * GLOBAL_ACTION_LOCK_SCREEN locks like the power key, so fingerprint/face unlock keeps working.
 * Its config (res/xml/accessibility_service.xml) does not allow reading window content.
 */
class LockAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        instance = this
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    companion object {
        @Volatile
        var instance: LockAccessibilityService? = null
            private set
    }
}

/** Device admin fallback. Only requests the "force-lock" policy (see res/xml/device_admin.xml). */
class LockAdminReceiver : DeviceAdminReceiver()

object ScreenLocker {

    fun adminComponent(context: Context) = ComponentName(context, LockAdminReceiver::class.java)

    fun isAccessibilityEnabled(context: Context): Boolean {
        val expected = ComponentName(context, LockAccessibilityService::class.java)
        val enabled = Settings.Secure.getString(
            context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == expected }
    }

    fun isAdminActive(context: Context): Boolean =
        context.getSystemService(DevicePolicyManager::class.java).isAdminActive(adminComponent(context))

    fun isReady(context: Context, method: LockMethod): Boolean = when (method) {
        LockMethod.ACCESSIBILITY -> isAccessibilityEnabled(context)
        LockMethod.DEVICE_ADMIN -> isAdminActive(context)
    }

    /** Returns true if the lock was triggered. */
    fun lock(context: Context, method: LockMethod): Boolean = when (method) {
        LockMethod.ACCESSIBILITY ->
            LockAccessibilityService.instance?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN) == true
        LockMethod.DEVICE_ADMIN -> if (isAdminActive(context)) {
            context.getSystemService(DevicePolicyManager::class.java).lockNow()
            true
        } else false
    }

    fun accessibilitySettingsIntent() =
        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun requestAdminIntent(context: Context, explanation: String) =
        Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent(context))
            .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, explanation)

    fun removeAdmin(context: Context) {
        context.getSystemService(DevicePolicyManager::class.java).removeActiveAdmin(adminComponent(context))
    }
}
