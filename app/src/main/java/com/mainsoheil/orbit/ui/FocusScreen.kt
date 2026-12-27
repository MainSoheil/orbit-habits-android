package com.mainsoheil.orbit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mainsoheil.orbit.data.OrbitData
import com.mainsoheil.orbit.domain.formatTimer
import com.mainsoheil.orbit.notifications.NotificationHelper
import java.time.LocalDate
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(data: OrbitData, viewModel: FocusViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var habitMenuOpen by remember { mutableStateOf(false) }
    val activeHabits = data.habits.filter { !it.archived }
    val linkedHabit = activeHabits.firstOrNull { it.id == state.linkedHabitId }
    val sprintsToday = data.focusSessions.count { it.date == LocalDate.now() }

    Column(
        Modifier.fillMaxSize().background(OrbitDeep)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            "Focus",
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            linkedHabit?.let { "${it.emoji} ${it.name}" } ?: "One sprint at a time.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFB9B7D9),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(28.dp))

        Box(contentAlignment = Alignment.Center) {
            ProgressRing(
                progress = state.progress,
                size = 260.dp,
                strokeWidth = 16.dp,
                color = OrbitCoral,
                trackColor = Color(0xFF2A2A4A),
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    formatTimer(state.remainingSeconds),
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    "of ${formatTimer(state.totalSeconds)} · $sprintsToday sprint(s) today",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFB9B7D9),
                )
                if (state.justFinished) {
                    Spacer(Modifier.height(8.dp))
                    Text("🎉 Sprint complete!", color = OrbitMint,
                        style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        Spacer(Modifier.height(28.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(56.dp).clip(CircleShape).background(Color(0xFF1C1C38))
                    .clickable { viewModel.reset() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "Reset timer", tint = Color.White)
            }
            Box(
                Modifier.size(80.dp).clip(CircleShape).background(OrbitCoral)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.startOrPause {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            NotificationHelper.showReminder(
                                context,
                                "Focus sprint complete 🎉",
                                "Nice work. Take a short break, then keep the orbit going.",
                                id = 1002,
                            )
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (state.running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (state.running) "Pause" else "Start",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp),
                )
            }
            Box(Modifier.size(56.dp))
        }
        Spacer(Modifier.height(28.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(15, 25, 45, 60).forEach { minutes ->
                FilterChip(
                    selected = state.totalSeconds == minutes * 60,
                    onClick = { viewModel.setDuration(minutes) },
                    label = { Text("${minutes}m") },
                    enabled = !state.running,
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        Box {
            Box(
                Modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFF1C1C38))
                    .clickable { habitMenuOpen = true }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Text(
                    linkedHabit?.let { "Linked: ${it.emoji} ${it.name}  ▾" }
                        ?: "Link to a habit (optional)  ▾",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            DropdownMenu(expanded = habitMenuOpen, onDismissRequest = { habitMenuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("No linked habit") },
                    onClick = { viewModel.setLinkedHabit(null); habitMenuOpen = false },
                )
                activeHabits.forEach { habit ->
                    DropdownMenuItem(
                        text = { Text("${habit.emoji} ${habit.name}") },
                        onClick = { viewModel.setLinkedHabit(habit.id); habitMenuOpen = false },
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Finishing a sprint logs its minutes to Stats. Resetting logs whole minutes already focused.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFB9B7D9),
        )
        Spacer(Modifier.height(100.dp))
    }
}

