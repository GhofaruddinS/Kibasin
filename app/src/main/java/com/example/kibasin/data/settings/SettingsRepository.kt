package com.example.kibasin.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String) { SISTEM("Sistem"), TERANG("Terang"), GELAP("Gelap") }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SISTEM,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    /** 0 = otomatis (semester terbesar yang punya mata kuliah). */
    val semesterAktif: Int = 0
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kibasin_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val REMINDER_ON = booleanPreferencesKey("reminder_on")
        val HOUR = intPreferencesKey("reminder_hour")
        val MINUTE = intPreferencesKey("reminder_minute")
        val SEMESTER = intPreferencesKey("semester_aktif")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME] ?: "") }
                .getOrDefault(ThemeMode.SISTEM),
            reminderEnabled = p[Keys.REMINDER_ON] ?: false,
            reminderHour = p[Keys.HOUR] ?: 19,
            reminderMinute = p[Keys.MINUTE] ?: 0,
            semesterAktif = p[Keys.SEMESTER] ?: 0
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setReminderEnabled(aktif: Boolean) {
        context.dataStore.edit { it[Keys.REMINDER_ON] = aktif }
    }

    suspend fun setReminderTime(jam: Int, menit: Int) {
        context.dataStore.edit {
            it[Keys.HOUR] = jam
            it[Keys.MINUTE] = menit
        }
    }

    suspend fun setSemesterAktif(semester: Int) {
        context.dataStore.edit { it[Keys.SEMESTER] = semester }
    }
}
