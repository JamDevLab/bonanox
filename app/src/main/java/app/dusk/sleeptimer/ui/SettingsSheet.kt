package app.dusk.sleeptimer.ui

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.dusk.sleeptimer.LockMethod
import app.dusk.sleeptimer.R
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    model: SettingsModel,
    adminActive: Boolean,
    onRemoveAdmin: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))

            SwitchRow(stringResource(R.string.setting_fade), stringResource(R.string.setting_fade_desc), model.fadeEnabled) {
                model.fadeEnabled = it
            }
            AnimatedVisibility(model.fadeEnabled) {
                Column(Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp)) {
                    Text(
                        stringResource(R.string.setting_fade_duration, model.fadeSeconds),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Slider(
                        value = model.fadeSeconds.toFloat(),
                        onValueChange = { model.fadeSeconds = (it / 15f).roundToInt() * 15 },
                        valueRange = 15f..180f,
                        steps = 10,
                    )
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))

            SwitchRow(stringResource(R.string.setting_lock), stringResource(R.string.setting_lock_desc), model.lockEnabled) {
                model.lockEnabled = it
            }
            AnimatedVisibility(model.lockEnabled) {
                Column {
                    RadioRow(
                        stringResource(R.string.lock_accessibility), stringResource(R.string.lock_accessibility_desc),
                        model.lockMethod == LockMethod.ACCESSIBILITY,
                    ) { model.lockMethod = LockMethod.ACCESSIBILITY }
                    RadioRow(
                        stringResource(R.string.lock_admin), stringResource(R.string.lock_admin_desc),
                        model.lockMethod == LockMethod.DEVICE_ADMIN,
                    ) { model.lockMethod = LockMethod.DEVICE_ADMIN }
                }
            }

            if (Build.VERSION.SDK_INT >= 31) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                SwitchRow(stringResource(R.string.setting_dynamic), stringResource(R.string.setting_dynamic_desc), model.dynamicColor) {
                    model.dynamicColor = it
                }
            }

            if (adminActive) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text(
                    stringResource(R.string.remove_admin_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                OutlinedButton(onClick = onRemoveAdmin, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.remove_admin))
                }
            }
        }
    }
}

/** The whole row is clickable (`toggleable`), not just the small switch – bigger touch target. */
@Composable
private fun SwitchRow(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun RadioRow(title: String, description: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
