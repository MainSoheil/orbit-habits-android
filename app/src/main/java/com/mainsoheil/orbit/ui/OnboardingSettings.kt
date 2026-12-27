package com.mainsoheil.orbit.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mainsoheil.orbit.data.OrbitData
import com.mainsoheil.orbit.domain.ThemeMode
import com.mainsoheil.orbit.notifications.NotificationHelper
import com.mainsoheil.orbit.notifications.ReminderScheduler

@Composable
fun OrbitLogo(size: androidx.compose.ui.unit.Dp = 100.dp) {
    Canvas(Modifier.size(size)) {
        val center = Offset(this.size.width / 2, this.size.height / 2)
        drawCircle(
            color = OrbitViolet,
            radius = this.size.minDimension / 2.4f,
            center = center,
            style = Stroke(width = this.size.minDimension / 14f),
        )
        drawCircle(color = OrbitAmber, radius = this.size.minDimension / 6f, center = center)
        drawCircle(
            color = OrbitCoral,
            radius = this.size.minDimension / 9f,
            center = Offset(center.x + this.size.width / 3.1f, center.y - this.size.height / 3.1f),
        )
    }
}

@Composable
fun OnboardingScreen(onDone: (String) -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    val pages = listOf(
        Triple("Welcome to Orbit", "Build habits that stick,\nfocus in gentle sprints.", "✓  Track daily habits & streaks"),
        Triple("Small steps daily", "One tap to complete.\nStreaks keep you moving.", "◉  Focus timer linked to habits"),
        Triple("See progress grow", "Charts and achievements\nshow your steady orbit.", "▥  Your data stays on your phone"),
    )
    Column(
        Modifier.fillMaxSize().background(OrbitDeep).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(72.dp))
        OrbitLogo(110.dp)
        Spacer(Modifier.height(36.dp))
        Text(pages[page].first, style = MaterialTheme.typography.displaySmall, color = Color.White)
        Spacer(Modifier.height(14.dp))
        Text(pages[page].second, style = MaterialTheme.typography.bodyLarge, color = Color(0xFFB9B7D9))
        Spacer(Modifier.height(28.dp))
        Text(pages[page].third, style = MaterialTheme.typography.titleMedium, color = Color.White)
        if (page == pages.lastIndex) {
            Spacer(Modifier.height(28.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your name (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pages.indices.forEach { index ->
                Box(
                    Modifier.size(if (index == page) 22.dp else 9.dp, 9.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (index == page) OrbitAmber else Color(0xFF34345C))
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                if (page < pages.lastIndex) page++ else onDone(name)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = OrbitCoral),
        ) {
            Text(if (page < pages.lastIndex) "Continue" else "Get started")
        }
        if (page < pages.lastIndex) {
            TextButton(onClick = { onDone(name) }) {
                Text("Skip", color = Color(0xFFB9B7D9))
            }
        }
        Spacer(Modifier.height(36.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    data: OrbitData,
    viewModel: OrbitViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = data.preferences
    var name by remember(prefs.name) { mutableStateOf(prefs.name) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setReminder(true, prefs.reminderHour, prefs.reminderMinute)
            ReminderScheduler.schedule(context, prefs.reminderHour, prefs.reminderMinute)
        } else {
            permissionDenied = true
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Settings", style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(20.dp))

        SectionTitle("Profile")
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your name") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(Modifier.size(10.dp))
            Button(
                onClick = { viewModel.setName(name) },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrbitCoral),
            ) { Text("Save") }
        }
        Spacer(Modifier.height(28.dp))

        SectionTitle("Appearance")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = prefs.themeMode == mode,
                    onClick = { viewModel.setThemeMode(mode) },
                    label = { Text(mode.name.lowercase().replaceFirstChar(Char::uppercase)) },
                )
            }
        }
        Spacer(Modifier.height(28.dp))

        SectionTitle("Daily reminder")
        Spacer(Modifier.height(6.dp))
        Text(
            "A gentle daily nudge at your chosen time. Orbit only asks for notification permission when you turn this on.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Reminder",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Switch(
                checked = prefs.reminderEnabled,
                onCheckedChange = { enabled ->
                    if (enabled) {
                        if (Build.VERSION.SDK_INT >= 33 &&
                            !NotificationHelper.hasPermission(context)
                        ) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.setReminder(true, prefs.reminderHour, prefs.reminderMinute)
                            ReminderScheduler.schedule(
                                context, prefs.reminderHour, prefs.reminderMinute
                            )
                        }
                    } else {
                        viewModel.setReminder(false, prefs.reminderHour, prefs.reminderMinute)
                        ReminderScheduler.cancel(context)
                    }
                },
            )
        }
        if (permissionDenied) {
            Text(
                "Notifications are off for Orbit. Enable them in Android Settings to use reminders.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier.clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { showTimePicker = true }
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                "Time: %02d:%02d".format(prefs.reminderHour, prefs.reminderMinute),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Spacer(Modifier.height(28.dp))

        SectionTitle("Share")
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "I'm building better habits with Orbit — small habits, steady orbit. 🪐"
                    )
                }
                context.startActivity(Intent.createChooser(intent, "Share Orbit"))
            },
            shape = RoundedCornerShape(16.dp),
        ) { Text("Share Orbit") }
        Spacer(Modifier.height(28.dp))

        SectionTitle("Data")
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { showReset = true },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) { Text("Reset all data") }
        Spacer(Modifier.height(28.dp))
        Text(
            "Orbit 1.0.0 · Local-first: your habits live on this phone. No account, no tracking.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(40.dp))
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = prefs.reminderHour,
            initialMinute = prefs.reminderMinute,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Reminder time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setReminder(
                        prefs.reminderEnabled, timeState.hour, timeState.minute
                    )
                    if (prefs.reminderEnabled) {
                        ReminderScheduler.schedule(context, timeState.hour, timeState.minute)
                    }
                    showTimePicker = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
        )
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text("Reset all data?") },
            text = { Text("All habits, completions and focus sessions will be deleted. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAllData()
                    showReset = false
                }) { Text("Reset", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) { Text("Cancel") }
            },
        )
    }
}
