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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mainsoheil.orbit.data.OrbitData
import com.mainsoheil.orbit.domain.Habit
import com.mainsoheil.orbit.domain.StreakCalculator
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    data: OrbitData,
    onToggle: (Habit, Boolean) -> Unit,
    onSaveHabit: (Habit) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val today = LocalDate.now()
    val active = data.habits.filter { !it.archived }
    val scheduled = active.filter { it.isScheduledOn(today) }
    val doneIds = data.completions.filter { it.date == today }.map { it.habitId }.toSet()
    val doneCount = scheduled.count { it.id in doneIds }
    val streak = StreakCalculator.currentStreak(
        data.completions.map { it.date }.toSet(), today
    )
    var showEditor by remember { mutableStateOf(false) }

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
    val nameSuffix = data.preferences.name.takeIf { it.isNotBlank() }?.let { ", $it" } ?: ""

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showEditor = true }, containerColor = OrbitCoral) {
                Icon(Icons.Filled.Add, contentDescription = "Add habit", tint = Color.White)
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("$greeting$nameSuffix", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
                Spacer(Modifier.height(16.dp))
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                        .background(OrbitNavy).padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(
                            progress = if (scheduled.isEmpty()) 0f
                            else doneCount.toFloat() / scheduled.size,
                            centerText = if (scheduled.isEmpty()) "—"
                            else "${doneCount * 100 / scheduled.size}%",
                            centerTextColor = Color.White,
                            trackColor = Color(0xFF2A2A4A),
                        )
                        Spacer(Modifier.width(20.dp))
                        Column {
                            Text(
                                "$doneCount of ${scheduled.size} done today",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (streak > 0) "🔥 $streak-day streak\nKeep the orbit going!"
                                else "Start today's orbit with one small win.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFB9B7D9),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                SectionTitle("Today's habits", "＋ Add") { showEditor = true }
            }
            if (scheduled.isEmpty()) {
                item {
                    EmptyState(
                        "🪐", "Nothing scheduled today",
                        "Enjoy the rest day, or add a habit with the + button.",
                    )
                }
            }
            items(scheduled, key = { it.id }) { habit ->
                val habitStreak = StreakCalculator.currentStreak(
                    data.completions.filter { it.habitId == habit.id }.map { it.date }.toSet(),
                    today,
                )
                HabitCard(
                    habit = habit,
                    subtitle = "${habit.repeatLabel()} · 🔥 $habitStreak",
                    done = habit.id in doneIds,
                    onToggle = { onToggle(habit, habit.id !in doneIds) },
                )
            }
            item { Spacer(Modifier.height(84.dp)) }
        }
    }

    if (showEditor) {
        HabitEditorSheet(
            initial = null,
            onDismiss = { showEditor = false },
            onSave = { habit ->
                onSaveHabit(habit)
                showEditor = false
            },
        )
    }
}
