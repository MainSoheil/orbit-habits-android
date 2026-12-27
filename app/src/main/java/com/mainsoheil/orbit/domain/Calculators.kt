package com.mainsoheil.orbit.domain

import java.time.LocalDate

/** Pure streak/statistics logic, kept free of Android so it is unit-testable. */
object StreakCalculator {

    /**
     * Consecutive days ending today (or yesterday, so an unfinished today
     * does not break the streak yet) on which [doneDates] contains the day.
     */
    fun currentStreak(doneDates: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (today in doneDates) today else today.minusDays(1)
        var streak = 0
        while (cursor in doneDates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun bestStreak(doneDates: Set<LocalDate>): Int {
        if (doneDates.isEmpty()) return 0
        val sorted = doneDates.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            run = if (sorted[i] == sorted[i - 1].plusDays(1)) run + 1 else 1
            if (run > best) best = run
        }
        return best
    }
}

object StatsCalculator {

    /** Completions per day for the [days] days ending at [today], oldest first. */
    fun completionsPerDay(
        completions: List<Completion>,
        today: LocalDate,
        days: Int = 7,
    ): List<Pair<LocalDate, Int>> {
        val byDate = completions.groupingBy { it.date }.eachCount()
        return (days - 1 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            date to (byDate[date] ?: 0)
        }
    }

    /**
     * Percentage of scheduled habit-days completed in the last [windowDays].
     * Only days on/after each habit's creation count toward the denominator.
     */
    fun completionPercent(
        habits: List<Habit>,
        completions: List<Completion>,
        today: LocalDate,
        windowDays: Int = 30,
    ): Int {
        val active = habits.filter { !it.archived }
        if (active.isEmpty()) return 0
        val done = completions.map { it.habitId to it.date }.toSet()
        var scheduled = 0
        var completed = 0
        for (offset in 0 until windowDays) {
            val date = today.minusDays(offset.toLong())
            for (habit in active) {
                val created = java.time.Instant.ofEpochMilli(habit.createdAt)
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
                if (!date.isBefore(created) && habit.isScheduledOn(date)) {
                    scheduled++
                    if ((habit.id to date) in done) completed++
                }
            }
        }
        return if (scheduled == 0) 0 else (completed * 100 / scheduled)
    }

    fun focusMinutesSince(sessions: List<FocusSession>, from: LocalDate): Int =
        sessions.filter { !it.date.isBefore(from) }.sumOf { it.minutes }

    fun achievements(
        habits: List<Habit>,
        completions: List<Completion>,
        sessions: List<FocusSession>,
        today: LocalDate,
    ): List<Achievement> {
        val anyDoneDates = completions.map { it.date }.toSet()
        val streak = StreakCalculator.currentStreak(anyDoneDates, today)
        val best = StreakCalculator.bestStreak(anyDoneDates)
        return listOf(
            Achievement("🌱", "First step", "Complete your first habit", completions.isNotEmpty()),
            Achievement("🔥", "Week warrior", "Reach a 7-day streak", best >= 7),
            Achievement("🏆", "Orbit master", "Reach a 30-day streak", best >= 30),
            Achievement("🎯", "Deep focus", "Finish 10 focus sprints", sessions.size >= 10),
            Achievement("⭐", "Century club", "Complete 100 habits", completions.size >= 100),
            Achievement("🪐", "Steady orbit", "Keep 5 active habits", habits.count { !it.archived } >= 5),
        ).also { require(streak >= 0) }
    }
}

fun formatTimer(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    return "%02d:%02d".format(safe / 60, safe % 60)
}
