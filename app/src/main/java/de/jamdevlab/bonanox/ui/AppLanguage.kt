package de.jamdevlab.bonanox.ui

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.annotation.RequiresApi
import de.jamdevlab.bonanox.R

/**
 * In-app language choice. Uses the per-app language API of Android 13+ (LocaleManager), so the choice
 * is the same one the user sees under System settings → Apps → Languages. No extra library needed.
 */
enum class AppLanguage(val tag: String?, val label: Int) {
    SYSTEM(null, R.string.language_system),
    ENGLISH("en", R.string.language_english),
    GERMAN("de", R.string.language_german);

    companion object {
        @RequiresApi(33)
        fun current(context: Context): AppLanguage {
            val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
            if (locales.isEmpty) return SYSTEM
            return entries.firstOrNull { it.tag == locales[0].language } ?: SYSTEM
        }

        fun apply(context: Context, language: AppLanguage) {
            if (Build.VERSION.SDK_INT < 33) return
            val list = language.tag?.let { LocaleList.forLanguageTags(it) } ?: LocaleList.getEmptyLocaleList()
            context.getSystemService(LocaleManager::class.java).applicationLocales = list
        }
    }
}
