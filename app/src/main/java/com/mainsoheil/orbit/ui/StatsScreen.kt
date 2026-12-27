package com.mainsoheil.orbit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mainsoheil.orbit.data.OrbitData
import com.mainsoheil.orbit.domain.StatsCalculator
import com.mainsoheil.orbit.domain.StreakCalculator
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun StatsScreen(data: OrbitData) {
    val today = LocalDate.now()
    val anyDone = data.completions.map { it.date }.toSet()
    val streak = StreakCalculator.currentStreak(anyDone, today)
    val best = StreakCalculator.bestStreak(anyDone)
    val percent = StatsCalculator.completionPercent(data.habits, data.completions, today)
    val focusWeek = StatsCalculator.focusMinutesSince(data.focusSessions, today.minusDays(6))
    val perDay = StatsCalculator.completionsPerDay(data.completions, today)
    val maxPerDay = (perDay.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    val achievements = StatsCalculator.achievements(
        data.habits, data.completions, data.focusSessions, today
    )

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Text("Your orbit", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Last 7 days · best streak $best day(s)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("🔥", "$streak", "day streak", Modifier.weight(1f))
                StatCard("✓", "$percent%", "completion", Modifier.weight(1f))
                StatCard(
                    "◉",
                    if (focusWeek >= 60) "%.1fh".format(focusWeek / 60f) else "${focusWeek}m",
                    "focus time",
                    Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(4.dp))
        }
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Habits completed", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth().height(140.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        perDay.forEachIndexed { index, (date, count) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$count", style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    Modifier.width(26.dp)
                                        .height((24 + 84 * count / maxPerDay).dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (index == perDay.lastIndex) OrbitCoral else OrbitViolet
                                        )
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    date.format(DateTimeFormatter.ofPattern("EEE")).take(2),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            SectionTitle("Achievements")
        }
        items(achievements, key = { it.title }) { achievement ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (achievement.unlocked) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(achievement.emoji, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(achievement.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            achievement.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        if (achievement.unlocked) "Unlocked" else "Locked",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (achievement.unlocked) OrbitMint
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(84.dp)) }
    }
}

@Composable
private fun StatCard(emoji: String, value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(emoji, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
