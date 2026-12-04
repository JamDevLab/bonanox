package app.dusk.sleeptimer.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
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
import app.dusk.sleeptimer.LockMethod
import app.dusk.sleeptimer.R
import app.dusk.sleeptimer.lock.ScreenLocker
import app.dusk.sleeptimer.service.TimerService

enum class SetupIssue { NOTIFICATIONS, EXACT_ALARM, LOCK }

/** Things the user still has to allow. Recomputed whenever the app comes back to the foreground. */
fun findSetupIssues(context: Context, lockEnabled: Boolean, lockMethod: LockMethod): List<SetupIssue> = buildList {
    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) add(SetupIssue.NOTIFICATIONS)
    if (!TimerService.canScheduleExactAlarms(context)) add(SetupIssue.EXACT_ALARM)
    if (lockEnabled && !ScreenLocker.isReady(context, lockMethod)) add(SetupIssue.LOCK)
}

fun appInfoIntent(context: Context) =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

fun exactAlarmIntent(context: Context) =
    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.fromParts("package", context.packageName, null))

@Composable
fun SetupCard(
    issue: SetupIssue,
    lockMethod: LockMethod,
    onAction: () -> Unit,
    onAppInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (icon, title, desc) = when (issue) {
        SetupIssue.NOTIFICATIONS -> Triple(Icons.Filled.Notifications, R.string.setup_notif_title, R.string.setup_notif_desc)
        SetupIssue.EXACT_ALARM -> Triple(Icons.Filled.DateRange, R.string.setup_exact_title, R.string.setup_exact_desc)
        SetupIssue.LOCK -> if (lockMethod == LockMethod.ACCESSIBILITY) {
            Triple(Icons.Filled.Lock, R.string.setup_a11y_title, R.string.setup_a11y_desc)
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
        secondaryLabel = if (issue == SetupIssue.LOCK && lockMethod == LockMethod.ACCESSIBILITY) {
            stringResource(R.string.app_info)
        } else null,
        onSecondary = onAppInfo,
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
    secondaryLabel: String?,
    onSecondary: () -> Unit,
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
                    if (secondaryLabel != null) TextButton(onClick = onSecondary) { Text(secondaryLabel) }
                    FilledTonalButton(onClick = onAction) { Text(actionLabel) }
                }
            }
        }
    }
}
