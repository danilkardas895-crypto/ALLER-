package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.theme.AlarmTheme

enum class DarkModeOption {
    SYSTEM, LIGHT, DARK
}

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("alarm_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_THEME = "key_theme"
        private const val KEY_TIME_FORMAT_24 = "key_time_format_24"
        private const val KEY_SNOOZE_MINUTES = "key_snooze_minutes"
        private const val KEY_VOLUME = "key_volume"
        private const val KEY_VIBRATE = "key_vibrate"
        private const val KEY_DARK_MODE = "key_dark_mode"
        private const val KEY_RINGTONE = "key_ringtone"
    }

    var selectedTheme: AlarmTheme
        get() {
            val name = prefs.getString(KEY_THEME, AlarmTheme.LAVENDER.name) ?: AlarmTheme.LAVENDER.name
            return try { AlarmTheme.valueOf(name) } catch (e: Exception) { AlarmTheme.LAVENDER }
        }
        set(value) = prefs.edit().putString(KEY_THEME, value.name).apply()

    var is24HourFormat: Boolean
        get() = prefs.getBoolean(KEY_TIME_FORMAT_24, true)
        set(value) = prefs.edit().putBoolean(KEY_TIME_FORMAT_24, value).apply()

    var snoozeDurationMinutes: Int
        get() = prefs.getInt(KEY_SNOOZE_MINUTES, 5)
        set(value) = prefs.edit().putInt(KEY_SNOOZE_MINUTES, value).apply()

    var alarmVolume: Float
        get() = prefs.getFloat(KEY_VOLUME, 0.7f)
        set(value) = prefs.edit().putFloat(KEY_VOLUME, value).apply()

    var isVibrateEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIBRATE, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATE, value).apply()

    var darkModeOption: DarkModeOption
        get() {
            val name = prefs.getString(KEY_DARK_MODE, DarkModeOption.SYSTEM.name) ?: DarkModeOption.SYSTEM.name
            return try { DarkModeOption.valueOf(name) } catch (e: Exception) { DarkModeOption.SYSTEM }
        }
        set(value) = prefs.edit().putString(KEY_DARK_MODE, value.name).apply()

    var defaultRingtone: String
        get() = prefs.getString(KEY_RINGTONE, "Classic Bell") ?: "Classic Bell"
        set(value) = prefs.edit().putString(KEY_RINGTONE, value).apply()
}
