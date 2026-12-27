package com.mainsoheil.orbit.domain

import java.time.DayOfWeek
import java.time.LocalDate

/** A habit the user wants to repeat on selected days of the week. */
data class Habit(
    val id: Long = 0,
    val name: String,
    val emoji: String,
    val colorArgb: Long,
    val repeatDays: Set<DayOfWeek>,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
) {
    fun isScheduledOn(date: LocalDate): Boolean = date.dayOfWeek in repeatDays
    fun repeatLabel(): String = when {
        repeatDays.size == 7 -> "Daily"
        repeatDays == setOf(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
        ) -> "Weekdays"
        else -> repeatDays.sorted().joinToString(", ") { it.name.take(3).lowercase().replaceFirstChar(Char::uppercase) }
    }
}

data class Completion(val habitId: Long, val date: LocalDate)

data class FocusSession(
    val id: Long = 0,
    val habitId: Long?,
    val minutes: Int,
    val date: LocalDate,
)

data class Achievement(
    val emoji: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class UserPreferences(
    val name: String = "",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingDone: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
)
