package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ThemeMode
import com.example.model.ThemePalette
import com.example.model.UnitPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.hydroDataStore by preferencesDataStore(name = "hydrofit_prefs")

data class LocalAppPrefs(
    val themePalette: ThemePalette = ThemePalette.OCEAN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val primaryUnit: UnitPreference = UnitPreference.ML,
    val remindersEnabled: Boolean = true,
    val reminderIntervalMinutes: Int = 60,
    val reminderStartHour: Int = 8,
    val reminderEndHour: Int = 21,
    val reminderMessage: String = "Time for a refreshing glass of water to stay energized!"
)

class LocalPrefsStore(private val context: Context) {
    private object Keys {
        val PALETTE = stringPreferencesKey("theme_palette")
        val MODE = stringPreferencesKey("theme_mode")
        val UNIT = stringPreferencesKey("primary_unit")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val REMINDER_INTERVAL = intPreferencesKey("reminder_interval_min")
        val REMINDER_START = intPreferencesKey("reminder_start_hour")
        val REMINDER_END = intPreferencesKey("reminder_end_hour")
        val REMINDER_MSG = stringPreferencesKey("reminder_message")
    }

    val prefsFlow: Flow<LocalAppPrefs> = context.hydroDataStore.data.map { prefs ->
        LocalAppPrefs(
            themePalette = ThemePalette.fromRaw(prefs[Keys.PALETTE]),
            themeMode = ThemeMode.fromRaw(prefs[Keys.MODE]),
            primaryUnit = UnitPreference.fromRaw(prefs[Keys.UNIT]),
            remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: true,
            reminderIntervalMinutes = prefs[Keys.REMINDER_INTERVAL] ?: 60,
            reminderStartHour = prefs[Keys.REMINDER_START] ?: 8,
            reminderEndHour = prefs[Keys.REMINDER_END] ?: 21,
            reminderMessage = prefs[Keys.REMINDER_MSG]
                ?: "Time for a refreshing glass of water to stay energized!"
        )
    }

    suspend fun getSnapshot(): LocalAppPrefs = prefsFlow.first()

    suspend fun saveTheme(palette: ThemePalette, mode: ThemeMode) {
        context.hydroDataStore.edit { prefs ->
            prefs[Keys.PALETTE] = palette.code
            prefs[Keys.MODE] = mode.code
        }
    }

    suspend fun saveUnit(unit: UnitPreference) {
        context.hydroDataStore.edit { prefs ->
            prefs[Keys.UNIT] = unit.code
        }
    }

    suspend fun saveReminderConfig(
        enabled: Boolean,
        intervalMinutes: Int,
        startHour: Int,
        endHour: Int,
        message: String
    ) {
        context.hydroDataStore.edit { prefs ->
            prefs[Keys.REMINDERS_ENABLED] = enabled
            prefs[Keys.REMINDER_INTERVAL] = intervalMinutes
            prefs[Keys.REMINDER_START] = startHour
            prefs[Keys.REMINDER_END] = endHour
            prefs[Keys.REMINDER_MSG] = message
        }
    }
}
