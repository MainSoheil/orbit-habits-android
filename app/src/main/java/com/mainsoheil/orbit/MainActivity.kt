package com.mainsoheil.orbit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mainsoheil.orbit.ui.FocusScreen
import com.mainsoheil.orbit.ui.FocusViewModel
import com.mainsoheil.orbit.ui.HabitsScreen
import com.mainsoheil.orbit.ui.OnboardingScreen
import com.mainsoheil.orbit.ui.OrbitCoral
import com.mainsoheil.orbit.ui.OrbitTheme
import com.mainsoheil.orbit.ui.OrbitViewModel
import com.mainsoheil.orbit.ui.SettingsScreen
import com.mainsoheil.orbit.ui.StatsScreen
import com.mainsoheil.orbit.ui.TodayScreen
import java.time.LocalDate

private data class Destination(val route: String, val label: String, val icon: ImageVector)

private val Destinations = listOf(
    Destination("today", "Today", Icons.Filled.CheckCircle),
    Destination("habits", "Habits", Icons.Filled.List),
    Destination("focus", "Focus", Icons.Filled.Timer),
    Destination("stats", "Stats", Icons.Filled.BarChart),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as OrbitApplication).repository
        setContent {
            val orbitViewModel: OrbitViewModel = viewModel(
                factory = OrbitViewModel.factory(repository)
            )
            val focusViewModel: FocusViewModel = viewModel(
                factory = FocusViewModel.factory(repository)
            )
            val data by orbitViewModel.data.collectAsStateWithLifecycle()

            OrbitTheme(themeMode = data.preferences.themeMode) {
                when {
                    data.loading -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) { CircularProgressIndicator(color = OrbitCoral) }

                    !data.preferences.onboardingDone -> OnboardingScreen(
                        onDone = { name -> orbitViewModel.completeOnboarding(name) }
                    )

                    else -> OrbitApp(data, orbitViewModel, focusViewModel)
                }
            }
        }
    }
}

@Composable
private fun OrbitApp(
    data: com.mainsoheil.orbit.data.OrbitData,
    orbitViewModel: OrbitViewModel,
    focusViewModel: FocusViewModel,
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = currentRoute in Destinations.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(destination.icon, contentDescription = destination.label)
                            },
                            label = { Text(destination.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OrbitCoral,
                                selectedTextColor = OrbitCoral,
                                indicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "today",
            modifier = Modifier.padding(padding),
        ) {
            composable("today") {
                TodayScreen(
                    data = data,
                    onToggle = { habit, done ->
                        orbitViewModel.toggleHabit(habit, LocalDate.now(), done)
                    },
                    onSaveHabit = orbitViewModel::saveHabit,
                    onOpenSettings = { navController.navigate("settings") },
                )
            }
            composable("habits") {
                HabitsScreen(
                    data = data,
                    onSaveHabit = orbitViewModel::saveHabit,
                    onDeleteHabit = orbitViewModel::deleteHabit,
                    onSetArchived = orbitViewModel::setArchived,
                )
            }
            composable("focus") {
                FocusScreen(data = data, viewModel = focusViewModel)
            }
            composable("stats") {
                StatsScreen(data = data)
            }
            composable("settings") {
                SettingsScreen(
                    data = data,
                    viewModel = orbitViewModel,
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}
