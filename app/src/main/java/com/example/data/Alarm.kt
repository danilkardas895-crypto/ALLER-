package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class Alarm(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val isEnabled: Boolean = true,
    val label: String = "",
    val repeatDays: String = "", // Comma-separated indices, e.g. "1,2,3,4,5" (1=Mon, ..., 7=Sun)
    val ringtone: String = "Classic Bell",
    val isVibrate: Boolean = true,
    val colorTag: Int = 0, // Theme color overlay tag, 0 to 5
    val lastTriggeredTimeMillis: Long = 0L // To avoid immediate re-triggers
) {
    // Helper to check if a specific day is active
    fun repeatsOnDay(dayOfWeek: Int): Boolean {
        if (repeatDays.isEmpty()) return false
        val parts = repeatDays.split(",")
        return parts.contains(dayOfWeek.toString())
    }

    // Returns a beautiful label summarizing active days
    fun getRepeatDaysSummary(): String {
        if (repeatDays.isEmpty()) return "Once"
        val parts = repeatDays.split(",").mapNotNull { it.toIntOrNull() }.sorted()
        if (parts.size == 7) return "Every day"
        if (parts.size == 5 && !parts.contains(6) && !parts.contains(7)) return "Weekdays"
        if (parts.size == 2 && parts.contains(6) && parts.contains(7)) return "Weekends"
        
        val daysShort = listOf("", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        return parts.joinToString(", ") { daysShort.getOrElse(it) { "" } }
    }
}
