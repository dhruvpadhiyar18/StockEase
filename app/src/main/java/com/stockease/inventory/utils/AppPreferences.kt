package com.stockease.inventory.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

// Forcing overwrite to ensure all functions are present
object AppPreferences {

    private const val PREFS_NAME = "app_prefs"
    private const val KEY_LANGUAGE = "selected_language"
    private const val KEY_LAST_BACKUP = "last_backup_timestamp"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // --- Language Functions ---
    fun applySavedLanguage(context: Context) {
        val language = getLanguage(context)
        val localeList = if (language != null) LocaleListCompat.forLanguageTags(language) else LocaleListCompat.getEmptyLocaleList()
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    fun getLanguage(context: Context): String? {
        return getPreferences(context).getString(KEY_LANGUAGE, "en")
    }

    fun setLanguage(context: Context, languageCode: String) {
        getPreferences(context).edit().putString(KEY_LANGUAGE, languageCode).apply()
        applySavedLanguage(context)
    }

    // --- Backup Timestamp Functions ---
    fun saveLastBackupTimestamp(context: Context) {
        val timestamp = System.currentTimeMillis()
        getPreferences(context).edit().putLong(KEY_LAST_BACKUP, timestamp).apply()
    }

    fun getLastBackupTimestamp(context: Context): Long {
        return getPreferences(context).getLong(KEY_LAST_BACKUP, 0L)
    }
}