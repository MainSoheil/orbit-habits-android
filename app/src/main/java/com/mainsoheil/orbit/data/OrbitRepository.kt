package com.mainsoheil.orbit.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mainsoheil.orbit.domain.Completion
import com.mainsoheil.orbit.domain.FocusSession
import com.mainsoheil.orbit.domain.Habit
import com.mainsoheil.orbit.domain.ThemeMode
import com.mainsoheil.orbit.domain.UserPreferences
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "orbit_preferences")

/**
 * Single source of truth for Orbit data. The UI only talks to this
 * repository, so a future backend can replace the local implementation
 * behind the same flows.
 */
class OrbitRepository(
    private val context: Context,
    private val database: OrbitDatabase,
) {
    val habits: Flow<List<Habit>> = database.habitDao().observeAll()
        .map { entities -> entities.map { it.toDomain() } }

    val completions: Flow<List<Completion>> = database.completionDao().observeAll()
        .map { entities -> entities.map { Completion(it.habitId, LocalDate.ofEpochDay(it.epochDay)) } }

    val focusSessions: Flow<List<FocusSession>> = database.focusSessionDao().observeAll()
        .map { entities ->
            entities.map { FocusSession(it.id, it.habitId, it.minutes, LocalDate.ofEpochDay(it.epochDay)) }
        }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            name = prefs[KEY_NAME] ?: "",
            themeMode = prefs[KEY_THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            onboardingDone = prefs[KEY_ONBOARDING] ?: false,
            reminderEnabled = prefs[KEY_REMINDER_ENABLED] ?: false,
            reminderHour = prefs[KEY_REMINDER_HOUR] ?: 8,
            reminderMinute = prefs[KEY_REMINDER_MINUTE] ?: 0,
        )
    }

    suspend fun saveHabit(habit: Habit): Long {
        val entity = habit.toEntity()
        return if (habit.id == 0L) {
            database.habitDao().insert(entity)
        } else {
            database.habitDao().update(entity)
            habit.id
        }
    }

    suspend fun deleteHabit(habit: Habit) {
        database.completionDao().deleteForHabit(habit.id)
        database.habitDao().delete(habit.toEntity())
    }

    suspend fun setArchived(habit: Habit, archived: Boolean) {
        database.habitDao().update(habit.copy(archived = archived).toEntity())
    }

    suspend fun toggleCompletion(habitId: Long, date: LocalDate, done: Boolean) {
        if (done) {
            database.completionDao().insert(CompletionEntity(habitId, date.toEpochDay()))
        } else {
            database.completionDao().delete(habitId, date.toEpochDay())
        }
    }

    suspend fun logFocusSession(habitId: Long?, minutes: Int, date: LocalDate) {
        if (minutes <= 0) return
        database.focusSessionDao().insert(
            FocusSessionEntity(habitId = habitId, minutes = minutes, epochDay = date.toEpochDay())
        )
    }

    suspend fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        context.dataStore.edit { prefs ->
            val current = UserPreferences(
                name = prefs[KEY_NAME] ?: "",
                themeMode = prefs[KEY_THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,
                onboardingDone = prefs[KEY_ONBOARDING] ?: false,
                reminderEnabled = prefs[KEY_REMINDER_ENABLED] ?: false,
                reminderHour = prefs[KEY_REMINDER_HOUR] ?: 8,
                reminderMinute = prefs[KEY_REMINDER_MINUTE] ?: 0,
            )
            val next = transform(current)
            prefs[KEY_NAME] = next.name
            prefs[KEY_THEME] = next.themeMode.name
            prefs[KEY_ONBOARDING] = next.onboardingDone
            prefs[KEY_REMINDER_ENABLED] = next.reminderEnabled
            prefs[KEY_REMINDER_HOUR] = next.reminderHour
            prefs[KEY_REMINDER_MINUTE] = next.reminderMinute
        }
    }

    /** Seeds sample habits once, so the first launch feels alive. */
    suspend fun seedIfFirstLaunch() {
        var seeded = false
        context.dataStore.edit { prefs ->
            if (prefs[KEY_SEEDED] != true) {
                prefs[KEY_SEEDED] = true
                seeded = true
            }
        }
        if (!seeded) return
        val daily = DayOfWeek.entries.toSet()
        val weekdays = setOf(
            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
        )
        val samples = listOf(
            Habit(name = "Read 20 pages", emoji = "📚", colorArgb = 0xFF7C5CFF, repeatDays = daily),
            Habit(name = "Morning run", emoji = "🏃", colorArgb = 0xFFFF6B4A, repeatDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)),
            Habit(name = "Code for 1 hour", emoji = "💻", colorArgb = 0xFF4CC3FF, repeatDays = daily),
            Habit(name = "Meditate 10 minutes", emoji = "🧘", colorArgb = 0xFF2ED3A6, repeatDays = daily),
            Habit(name = "Review study notes", emoji = "✍️", colorArgb = 0xFFFFB020, repeatDays = weekdays),
        )
        samples.forEach { saveHabit(it) }
    }

    suspend fun resetAllData() {
        database.completionDao().deleteAll()
        database.focusSessionDao().deleteAll()
        database.habitDao().deleteAll()
        context.dataStore.edit { it[KEY_SEEDED] = true }
    }

    private fun HabitEntity.toDomain(): Habit = Habit(
        id = id,
        name = name,
        emoji = emoji,
        colorArgb = colorArgb,
        repeatDays = repeatDays.split(",").mapNotNull { it.toIntOrNull() }
            .map { DayOfWeek.of(it) }.toSet(),
        archived = archived,
        createdAt = createdAt,
    )

    private fun Habit.toEntity(): HabitEntity = HabitEntity(
        id = id,
        name = name,
        emoji = emoji,
        colorArgb = colorArgb,
        repeatDays = repeatDays.sorted().joinToString(",") { it.value.toString() },
        archived = archived,
        createdAt = createdAt,
    )

    private companion object {
        val KEY_NAME = stringPreferencesKey("name")
        val KEY_THEME = stringPreferencesKey("theme_mode")
        val KEY_ONBOARDING = booleanPreferencesKey("onboarding_done")
        val KEY_REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val KEY_REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val KEY_REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val KEY_SEEDED = booleanPreferencesKey("seeded")
    }
}

/** Combined app state emitted to the UI. */
data class OrbitData(
    val habits: List<Habit> = emptyList(),
    val completions: List<Completion> = emptyList(),
    val focusSessions: List<FocusSession> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val loading: Boolean = true,
)

fun OrbitRepository.observeData(): Flow<OrbitData> =
    combine(habits, completions, focusSessions, preferences) { h, c, f, p ->
        OrbitData(habits = h, completions = c, focusSessions = f, preferences = p, loading = false)
    }
