package com.mainsoheil.orbit

import com.mainsoheil.orbit.domain.Completion
import com.mainsoheil.orbit.domain.Habit
import com.mainsoheil.orbit.domain.StatsCalculator
import com.mainsoheil.orbit.domain.StreakCalculator
import com.mainsoheil.orbit.domain.formatTimer
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorsTest {

    private val today: LocalDate = LocalDate.of(2026, 12, 27)

    @Test
    fun currentStreak_countsConsecutiveDaysEndingToday() {
        val done = setOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(4))
        assertEquals(3, StreakCalculator.currentStreak(done, today))
    }

    @Test
    fun currentStreak_unfinishedTodayDoesNotBreakStreak() {
        val done = setOf(today.minusDays(1), today.minusDays(2))
        assertEquals(2, StreakCalculator.currentStreak(done, today))
    }

    @Test
    fun currentStreak_gapResetsToZero() {
        val done = setOf(today.minusDays(2), today.minusDays(3))
        assertEquals(0, StreakCalculator.currentStreak(done, today))
    }

    @Test
    fun bestStreak_findsLongestRun() {
        val done = setOf(
            today.minusDays(10), today.minusDays(9), today.minusDays(8),
            today.minusDays(5), today.minusDays(4),
        )
        assertEquals(3, StreakCalculator.bestStreak(done))
        assertEquals(0, StreakCalculator.bestStreak(emptySet()))
    }

    @Test
    fun completionsPerDay_bucketsOldestFirst() {
        val completions = listOf(
            Completion(1, today),
            Completion(2, today),
            Completion(1, today.minusDays(3)),
        )
        val perDay = StatsCalculator.completionsPerDay(completions, today)
        assertEquals(7, perDay.size)
        assertEquals(today.minusDays(6), perDay.first().first)
        assertEquals(1, perDay[3].second)
        assertEquals(2, perDay.last().second)
    }

    @Test
    fun completionPercent_respectsSchedule() {
        val created = today.minusDays(6)
            .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val habit = Habit(
            id = 1, name = "Read", emoji = "📚", colorArgb = 0xFF7C5CFF,
            repeatDays = DayOfWeek.entries.toSet(), createdAt = created,
        )
        val completions = (0..6).map { Completion(1, today.minusDays(it.toLong())) }
        assertEquals(100, StatsCalculator.completionPercent(listOf(habit), completions, today))
        assertEquals(
            0,
            StatsCalculator.completionPercent(listOf(habit), emptyList(), today),
        )
    }

    @Test
    fun habit_scheduledOnlyOnRepeatDays() {
        val habit = Habit(
            name = "Run", emoji = "🏃", colorArgb = 0xFFFF6B4A,
            repeatDays = setOf(DayOfWeek.MONDAY),
        )
        val monday = LocalDate.of(2026, 12, 28)
        assertEquals(DayOfWeek.MONDAY, monday.dayOfWeek)
        assertEquals(true, habit.isScheduledOn(monday))
        assertEquals(false, habit.isScheduledOn(monday.plusDays(1)))
        assertEquals("Mon", habit.repeatLabel())
    }

    @Test
    fun formatTimer_padsAndClamps() {
        assertEquals("25:00", formatTimer(25 * 60))
        assertEquals("01:05", formatTimer(65))
        assertEquals("00:00", formatTimer(-5))
    }
}
