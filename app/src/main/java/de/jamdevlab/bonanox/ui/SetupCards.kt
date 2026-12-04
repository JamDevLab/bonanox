package de.jamdevlab.bonanox.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import de.jamdevlab.bonanox.LockMethod
import de.jamdevlab.bonanox.R
import de.jamdevlab.bonanox.lock.ScreenLocker
import de.jamdevlab.bonanox.service.TimerService

enum class SetupIssue { NOTIFICATIONS, EXACT_ALARM, LOCK, BATTERY }

/** Things the user still has to allow. Recomputed whenever the app comes back to the foreground. */
fun findSetupIssues(
    context: Context,
    lockEnabled: Boolean,
    lockMethod: LockMethod,
    batteryHintDismissed: Boolean,
): List<SetupIssue> = buildList {
    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) add(SetupIssue.NOTIFICATIONS)
    if (!TimerService.canScheduleExactAlarms(context)) add(SetupIssue.EXACT_ALARM)
    if (lockEnabled && !ScreenLocker.isReady(context, lockMethod)) add(SetupIssue.LOCK)
    // Optional: vendors like Samsung stop background apps despite the foreground service.
    val power = context.getSystemService(PowerManager::class.java)
    if (!batteryHintDismissed && !power.isIgnoringBatteryOptimizations(context.packageName)) add(SetupIssue.BATTERY)
}

fun appInfoIntent(context: Context) =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

/** Asks directly "Allow Bona Nox to always run in the background?" (one tap for the user). */
@SuppressLint("BatteryLife")
fun batteryIntent(context: Context) =
    Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.fromParts("package", context.packageName, null))

fun exactAlarmIntent(context: Context) =
    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.fromParts("package", context.packageName, null))

@Composable
fun SetupCard(
    issue: SetupIssue,
    lockMethod: LockMethod,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
) {
    val (icon, title, desc) = when (issue) {
        SetupIssue.NOTIFICATIONS -> Triple(Icons.Filled.Notifications, R.string.setup_notif_title, R.string.setup_notif_desc)
        SetupIssue.EXACT_ALARM -> Triple(Icons.Filled.DateRange, R.string.setup_exact_title, R.string.setup_exact_desc)
        SetupIssue.BATTERY -> Triple(Icons.Filled.Warning, R.string.setup_battery_title, R.string.setup_battery_desc)
        SetupIssue.LOCK -> if (lockMethod == LockMethod.SCREEN_TIMEOUT) {
            Triple(Icons.Filled.Lock, R.string.setup_timeout_title, R.string.setup_timeout_desc)
        } else {
            Triple(Icons.Filled.Lock, R.string.setup_admin_title, R.string.setup_admin_desc)
        }
    }
    IssueCard(
        icon = icon,
        title = stringResource(title),
        description = stringResource(desc),
        actionLabel = stringResource(
            if (issue == SetupIssue.NOTIFICATIONS) R.string.allow else R.string.open_settings
        ),
        onAction = onAction,
        onDismiss = onDismiss,
        modifier = modifier,
    )
}

@Composable
private fun IssueCard(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    onDismiss: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.padding(top = 4.dp))
                Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    if (onDismiss != null) TextButton(onClick = onDismiss) { Text(stringResource(R.string.not_now)) }
                    FilledTonalButton(onClick = onAction) { Text(actionLabel) }
                }
            }
        }
    }
}
