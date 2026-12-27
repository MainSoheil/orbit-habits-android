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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mainsoheil.orbit.data.OrbitData
import com.mainsoheil.orbit.domain.Habit
import com.mainsoheil.orbit.domain.StreakCalculator
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun HabitsScreen(
    data: OrbitData,
    onSaveHabit: (Habit) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    onSetArchived: (Habit, Boolean) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Habit?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Habit?>(null) }
    val today = LocalDate.now()

    val filtered = data.habits.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true)
    }
    val active = filtered.filter { !it.archived }
    val archived = filtered.filter { it.archived }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { creating = true }, containerColor = OrbitCoral) {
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
                Text("Habits", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Tap a habit to edit it. Small steps, every day.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search habits") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                )
                Spacer(Modifier.height(8.dp))
            }
            if (active.isEmpty() && archived.isEmpty()) {
                item {
                    EmptyState(
                        "🌱", "No habits found",
                        if (query.isBlank()) "Create your first habit with the + button."
                        else "Nothing matches \"$query\".",
                    )
                }
            }
            items(active, key = { it.id }) { habit ->
                HabitRow(
                    habit = habit,
                    data = data,
                    today = today,
                    onEdit = { editing = habit },
                    onArchive = { onSetArchived(habit, true) },
                    onDelete = { deleting = habit },
                )
            }
            if (archived.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(8.dp))
                    SectionTitle("Archived")
                }
                items(archived, key = { it.id }) { habit ->
                    HabitRow(
                        habit = habit,
                        data = data,
                        today = today,
                        onEdit = { editing = habit },
                        onArchive = { onSetArchived(habit, false) },
                        onDelete = { deleting = habit },
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }
    }

    if (creating || editing != null) {
        HabitEditorSheet(
            initial = editing,
            onDismiss = { creating = false; editing = null },
            onSave = { habit ->
                onSaveHabit(habit)
                creating = false
                editing = null
            },
        )
    }

    deleting?.let { habit ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete habit?") },
            text = { Text("\"${habit.name}\" and its history will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteHabit(habit)
                    deleting = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun HabitRow(
    habit: Habit,
    data: OrbitData,
    today: LocalDate,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val doneDates = data.completions.filter { it.habitId == habit.id }.map { it.date }.toSet()
    val streak = StreakCalculator.currentStreak(doneDates, today)
    Box {
        Column {
            HabitCard(
                habit = habit,
                subtitle = "${habit.repeatLabel()} · 🔥 $streak day streak",
                done = null,
                onClick = onEdit,
            )
            // Last 7 days as dots, oldest first.
            Row(
                Modifier.padding(start = 78.dp, top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                (6 downTo 0).forEach { offset ->
                    val date = today.minusDays(offset.toLong())
                    val scheduled = habit.isScheduledOn(date)
                    val done = date in doneDates
                    Box(
                        Modifier.size(10.dp).clip(CircleShape).background(
                            when {
                                done -> OrbitMint
                                scheduled -> MaterialTheme.colorScheme.surfaceVariant
                                else -> Color.Transparent
                            }
                        )
                    )
                }
                Spacer(Modifier.weight(1f))
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Habit options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(if (habit.archived) "Restore" else "Archive") },
                            leadingIcon = {
                                Icon(
                                    if (habit.archived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                                    contentDescription = null,
                                )
                            },
                            onClick = { menuOpen = false; onArchive() },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                            onClick = { menuOpen = false; onDelete() },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditorSheet(
    initial: Habit?,
    onDismiss: () -> Unit,
    onSave: (Habit) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var emoji by remember { mutableStateOf(initial?.emoji ?: HabitEmojis.first()) }
    var color by remember { mutableStateOf(initial?.colorArgb ?: HabitColors.first()) }
    var days by remember {
        mutableStateOf(initial?.repeatDays ?: DayOfWeek.entries.toSet())
    }
    val nameError = when {
        name.isBlank() -> "Give your habit a name"
        name.length > 60 -> "Keep it under 60 characters"
        else -> null
    }
    val daysError = if (days.isEmpty()) "Choose at least one day" else null

    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp)) {
            Text(
                if (initial == null) "New habit" else "Edit habit",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Name") },
                placeholder = { Text("Read 20 pages") },
                singleLine = true,
                isError = nameError != null && name.isNotEmpty(),
                supportingText = { if (name.isNotEmpty() && nameError != null) Text(nameError) },
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text("Icon", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitEmojis.take(6).forEach { option ->
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .background(
                                if (option == emoji) Color(color)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { emoji = option },
                        contentAlignment = Alignment.Center,
                    ) { Text(option, style = MaterialTheme.typography.titleMedium) }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HabitEmojis.drop(6).forEach { option ->
                    Box(
                        Modifier.size(48.dp).clip(CircleShape)
                            .background(
                                if (option == emoji) Color(color)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .clickable { emoji = option },
                        contentAlignment = Alignment.Center,
                    ) { Text(option, style = MaterialTheme.typography.titleMedium) }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Colour", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HabitColors.forEach { option ->
                    Box(
                        Modifier.size(40.dp).clip(CircleShape).background(Color(option))
                            .clickable { color = option },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (option == color) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "Selected colour",
                                tint = Color.White,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Repeat", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = days.size == 7,
                    onClick = { days = DayOfWeek.entries.toSet() },
                    label = { Text("Daily") },
                )
                FilterChip(
                    selected = days == setOf(
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
                    ),
                    onClick = {
                        days = setOf(
                            DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
                        )
                    },
                    label = { Text("Weekdays") },
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DayOfWeek.entries.forEach { day ->
                    FilterChip(
                        selected = day in days,
                        onClick = {
                            days = if (day in days) days - day else days + day
                        },
                        label = { Text(day.name.take(2)) },
                    )
                }
            }
            if (daysError != null) {
                Text(daysError, color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(20.dp))
            androidx.compose.material3.Button(
                onClick = {
                    onSave(
                        Habit(
                            id = initial?.id ?: 0,
                            name = name.trim(),
                            emoji = emoji,
                            colorArgb = color,
                            repeatDays = days,
                            archived = initial?.archived ?: false,
                            createdAt = initial?.createdAt ?: System.currentTimeMillis(),
                        )
                    )
                },
                enabled = nameError == null && daysError == null,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(27.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = OrbitCoral
                ),
            ) {
                Text(if (initial == null) "Create habit" else "Save changes")
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
