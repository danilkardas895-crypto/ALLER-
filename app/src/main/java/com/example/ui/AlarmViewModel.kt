package com.example.ui

import android.app.Application
import android.os.Vibrator
import android.os.VibrationEffect
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Alarm
import com.example.data.AlarmRepository
import com.example.data.AppDatabase
import com.example.data.DarkModeOption
import com.example.data.SettingsManager
import com.example.ui.theme.AlarmTheme
import com.example.util.AlarmSoundManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class AlarmViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AlarmRepository(database.alarmDao())
    private val settingsManager = SettingsManager(application)
    private val soundManager = AlarmSoundManager()

    // Alarms list collected directly from Room DB flow
    val alarms: StateFlow<List<Alarm>> = repository.allAlarmsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI Configuration / Settings States
    val currentTheme = MutableStateFlow(settingsManager.selectedTheme)
    val is24HourFormat = MutableStateFlow(settingsManager.is24HourFormat)
    val snoozeDuration = MutableStateFlow(settingsManager.snoozeDurationMinutes)
    val alarmVolume = MutableStateFlow(settingsManager.alarmVolume)
    val isVibrateEnabled = MutableStateFlow(settingsManager.isVibrateEnabled)
    val darkModeOption = MutableStateFlow(settingsManager.darkModeOption)
    val defaultRingtone = MutableStateFlow(settingsManager.defaultRingtone)

    // Current Time Flow updating every 100ms for accurate and ultra-smooth clock dials
    private val _clockTime = MutableStateFlow(Calendar.getInstance())
    val clockTime: StateFlow<Calendar> = _clockTime.asStateFlow()

    // Triggered State (when a real or simulated alarm rings)
    private val _activeTriggeredAlarm = MutableStateFlow<Alarm?>(null)
    val activeTriggeredAlarm: StateFlow<Alarm?> = _activeTriggeredAlarm.asStateFlow()

    // Clock Updater & Automatic Alarm checking Job
    private var clockJob: Job? = null
    
    init {
        startClockAndAlarmEngine()
    }

    private fun startClockAndAlarmEngine() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                val now = Calendar.getInstance()
                _clockTime.value = now

                // Check alarms once every second (when seconds == 0, check matches)
                if (now.get(Calendar.SECOND) == 0 && _activeTriggeredAlarm.value == null) {
                    val currentHour = now.get(Calendar.HOUR_OF_DAY)
                    val currentMinute = now.get(Calendar.MINUTE)
                    // Calendar days: Sunday=1, Monday=2, Tuesday=3, Wednesday=4, Thursday=5, Friday=6, Saturday=7
                    // Custom alarm days: Monday=1 ... Sunday=7
                    val calendarDay = now.get(Calendar.DAY_OF_WEEK)
                    val ourDayOfWeek = when (calendarDay) {
                        Calendar.MONDAY -> 1
                        Calendar.TUESDAY -> 2
                        Calendar.WEDNESDAY -> 3
                        Calendar.THURSDAY -> 4
                        Calendar.FRIDAY -> 5
                        Calendar.SATURDAY -> 6
                        Calendar.SUNDAY -> 7
                        else -> 1
                    }

                    alarms.value.forEach { alarm ->
                        if (alarm.isEnabled) {
                            val matchesTime = alarm.hour == currentHour && alarm.minute == currentMinute
                            val matchesRepeat = alarm.repeatDays.isEmpty() || alarm.repeatsOnDay(ourDayOfWeek)
                            
                            val timeDiff = System.currentTimeMillis() - alarm.lastTriggeredTimeMillis
                            val isCooldownOk = timeDiff > 65 * 1000L // 65 second cooldown to avoid double firing

                            if (matchesTime && matchesRepeat && isCooldownOk) {
                                triggerAlarm(alarm)
                            }
                        }
                    }
                }
                delay(1000)
            }
        }
    }

    // Triggers an alarm (sets state + starts music and vibration)
    fun triggerAlarm(alarm: Alarm) {
        viewModelScope.launch {
            // Update last triggered timestamp to prevent immediate loops
            val updated = alarm.copy(lastTriggeredTimeMillis = System.currentTimeMillis())
            repository.updateAlarm(updated)
            
            _activeTriggeredAlarm.value = updated
            soundManager.playSound(updated.ringtone, settingsManager.alarmVolume)
            
            if (settingsManager.isVibrateEnabled) {
                triggerVibration()
            }
        }
    }

    // Vibrates device if setting enabled
    private fun triggerVibration() {
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (vibrator != null && vibrator.hasVibrator()) {
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    val pattern = longArrayOf(0, 400, 300, 400, 300)
                    val amplitudes = intArrayOf(0, 180, 0, 180, 0)
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, amplitudes, 1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0, 400, 300, 400), 1)
                }
            } catch (e: Exception) {
                // Ignore vibration failure in environments without drivers
            }
        }
    }

    private fun stopVibration() {
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        try {
            vibrator?.cancel()
        } catch (e: Exception) {
            // Ignore
        }
    }

    // Snoozes the ringing alarm by scheduling a temporary duplicate in X minutes
    fun snoozeActiveAlarm() {
        val current = _activeTriggeredAlarm.value ?: return
        stopRinging()

        viewModelScope.launch {
            val now = Calendar.getInstance()
            now.add(Calendar.MINUTE, settingsManager.snoozeDurationMinutes)
            
            val snoozeAlarm = Alarm(
                hour = now.get(Calendar.HOUR_OF_DAY),
                minute = now.get(Calendar.MINUTE),
                isEnabled = true,
                label = "Snooze: ${current.label.ifEmpty { "Alarm" }}",
                repeatDays = "", // One shot snooze
                ringtone = current.ringtone,
                isVibrate = current.isVibrate,
                colorTag = current.colorTag,
                lastTriggeredTimeMillis = 0L
            )
            repository.insertAlarm(snoozeAlarm)
        }
    }

    // Dismisses the alarm completely
    fun dismissActiveAlarm() {
        val current = _activeTriggeredAlarm.value ?: return
        stopRinging()

        // If the alarm was a snooze or once-off (no repeatDays), we disable it
        if (current.repeatDays.isEmpty()) {
            viewModelScope.launch {
                repository.updateAlarm(current.copy(isEnabled = false))
            }
        }
    }

    private fun stopRinging() {
        _activeTriggeredAlarm.value = null
        soundManager.stopSound()
        stopVibration()
    }

    // Methods to modify Alarms database
    fun addAlarm(hour: Int, minute: Int, label: String, repeatDays: Set<Int>, ringtone: String, colorTag: Int) {
        viewModelScope.launch {
            val repeatStr = repeatDays.sorted().joinToString(",")
            val newAlarm = Alarm(
                hour = hour,
                minute = minute,
                label = label,
                repeatDays = repeatStr,
                ringtone = ringtone,
                isVibrate = settingsManager.isVibrateEnabled,
                colorTag = colorTag
            )
            repository.insertAlarm(newAlarm)
        }
    }

    fun updateAlarm(alarm: Alarm) {
        viewModelScope.launch {
            repository.updateAlarm(alarm)
        }
    }

    fun toggleAlarmEnabled(alarm: Alarm) {
        viewModelScope.launch {
            repository.updateAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
        }
    }

    fun deleteAlarm(alarm: Alarm) {
        viewModelScope.launch {
            repository.deleteAlarm(alarm)
        }
    }

    // Sound Preview for Settings
    fun previewSound(soundName: String) {
        soundManager.playSound(soundName, settingsManager.alarmVolume)
    }

    fun stopSoundPreview() {
        soundManager.stopSound()
    }

    // Preferences Setters representing UI controls
    fun setTheme(theme: AlarmTheme) {
        settingsManager.selectedTheme = theme
        currentTheme.value = theme
    }

    fun set24HourFormat(enabled: Boolean) {
        settingsManager.is24HourFormat = enabled
        is24HourFormat.value = enabled
    }

    fun setSnoozeDuration(minutes: Int) {
        settingsManager.snoozeDurationMinutes = minutes
        snoozeDuration.value = minutes
    }

    fun setAlarmVolume(volume: Float) {
        settingsManager.alarmVolume = volume
        alarmVolume.value = volume
        // Adjust current playing volume dynamically
        soundManager.playSound(settingsManager.defaultRingtone, volume)
        viewModelScope.launch {
            delay(1500)
            soundManager.stopSound() // Auto stop after previewing new volume
        }
    }

    fun setVibrateEnabled(enabled: Boolean) {
        settingsManager.isVibrateEnabled = enabled
        isVibrateEnabled.value = enabled
    }

    fun setDarkModeOption(option: DarkModeOption) {
        settingsManager.darkModeOption = option
        darkModeOption.value = option
    }

    fun setDefaultRingtone(ringtone: String) {
        settingsManager.defaultRingtone = ringtone
        defaultRingtone.value = ringtone
    }

    override fun onCleared() {
        super.onCleared()
        clockJob?.cancel()
        soundManager.stopSound()
        stopVibration()
    }
}
