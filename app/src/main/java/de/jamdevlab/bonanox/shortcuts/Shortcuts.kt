package de.jamdevlab.bonanox.shortcuts

import android.content.Context
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import de.jamdevlab.bonanox.AppSettings
import de.jamdevlab.bonanox.R

/** Long-press on the launcher icon: one shortcut per preset (dynamic, because presets are configurable). */
object Shortcuts {

    private const val MAX = 4

    fun update(context: Context) {
        val shortcuts = AppSettings(context).presets.take(MAX).mapIndexed { i, minutes ->
            val label = context.getString(R.string.minutes_only, minutes)
            ShortcutInfoCompat.Builder(context, "preset_$i")
                .setShortLabel(label)
                .setLongLabel(context.getString(R.string.shortcut_start, minutes))
                .setIcon(IconCompat.createWithResource(context, R.drawable.ic_shortcut))
                .setIntent(ActionActivity.startIntent(context, minutes))
                .setRank(i)
                .build()
        }
        ShortcutManagerCompat.setDynamicShortcuts(context, shortcuts)
    }
}
