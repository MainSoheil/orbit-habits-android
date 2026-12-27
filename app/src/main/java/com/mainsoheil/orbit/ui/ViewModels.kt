package com.mainsoheil.orbit.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mainsoheil.orbit.data.OrbitData
import com.mainsoheil.orbit.data.OrbitRepository
import com.mainsoheil.orbit.data.observeData
import com.mainsoheil.orbit.domain.Habit
import com.mainsoheil.orbit.domain.ThemeMode
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OrbitViewModel(private val repository: OrbitRepository) : ViewModel() {

    val data: StateFlow<OrbitData> = repository.observeData()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OrbitData())

    init {
        viewModelScope.launch { repository.seedIfFirstLaunch() }
    }

    fun toggleHabit(habit: Habit, date: LocalDate, done: Boolean) {
        viewModelScope.launch { repository.toggleCompletion(habit.id, date, done) }
    }

    fun saveHabit(habit: Habit) {
        viewModelScope.launch { repository.saveHabit(habit) }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch { repository.deleteHabit(habit) }
    }

    fun setArchived(habit: Habit, archived: Boolean) {
        viewModelScope.launch { repository.setArchived(habit, archived) }
    }

    fun setName(name: String) = updatePrefs { it.copy(name = name.trim()) }
    fun setThemeMode(mode: ThemeMode) = updatePrefs { it.copy(themeMode = mode) }
    fun completeOnboarding(name: String) =
        updatePrefs { it.copy(onboardingDone = true, name = name.trim().ifEmpty { it.name }) }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) =
        updatePrefs { it.copy(reminderEnabled = enabled, reminderHour = hour, reminderMinute = minute) }

    fun resetAllData() {
        viewModelScope.launch { repository.resetAllData() }
    }

    private fun updatePrefs(transform: (com.mainsoheil.orbit.domain.UserPreferences) -> com.mainsoheil.orbit.domain.UserPreferences) {
        viewModelScope.launch { repository.updatePreferences(transform) }
    }

    companion object {
        fun factory(repository: OrbitRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    OrbitViewModel(repository) as T
            }
    }
}

data class FocusUiState(
    val totalSeconds: Int = 25 * 60,
    val remainingSeconds: Int = 25 * 60,
    val running: Boolean = false,
    val linkedHabitId: Long? = null,
    val sprintsToday: Int = 0,
    val justFinished: Boolean = false,
) {
    val progress: Float
        get() = if (totalSeconds == 0) 0f else 1f - remainingSeconds.toFloat() / totalSeconds
}

/**
 * Focus timer state lives in the ViewModel so rotation does not lose it.
 * A finished sprint logs its full minutes; cancelling logs whole minutes
 * already focused (at least one) so effort is never silently discarded.
 */
class FocusViewModel(private val repository: OrbitRepository) : ViewModel() {

    private val _state = MutableStateFlow(FocusUiState())
    val state: StateFlow<FocusUiState> = _state.asStateFlow()

    private var timerJob: Job? = null

    fun setDuration(minutes: Int) {
        if (_state.value.running) return
        _state.update {
            it.copy(totalSeconds = minutes * 60, remainingSeconds = minutes * 60, justFinished = false)
        }
    }

    fun setLinkedHabit(habitId: Long?) {
        _state.update { it.copy(linkedHabitId = habitId) }
    }

    fun startOrPause(onFinished: () -> Unit) {
        if (_state.value.running) {
            timerJob?.cancel()
            _state.update { it.copy(running = false) }
            return
        }
        if (_state.value.remainingSeconds <= 0) {
            _state.update { it.copy(remainingSeconds = it.totalSeconds, justFinished = false) }
        }
        _state.update { it.copy(running = true, justFinished = false) }
        timerJob = viewModelScope.launch {
            while (_state.value.remainingSeconds > 0) {
                delay(1_000)
                _state.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
            }
            val minutes = _state.value.totalSeconds / 60
            repository.logFocusSession(_state.value.linkedHabitId, minutes, LocalDate.now())
            _state.update {
                it.copy(running = false, justFinished = true, sprintsToday = it.sprintsToday + 1)
            }
            onFinished()
        }
    }

    fun reset(logPartial: Boolean = true) {
        timerJob?.cancel()
        val current = _state.value
        val elapsedMinutes = (current.totalSeconds - current.remainingSeconds) / 60
        if (logPartial && elapsedMinutes >= 1 && !current.justFinished) {
            viewModelScope.launch {
                repository.logFocusSession(current.linkedHabitId, elapsedMinutes, LocalDate.now())
            }
        }
        _state.update {
            it.copy(remainingSeconds = it.totalSeconds, running = false, justFinished = false)
        }
    }

    companion object {
        fun factory(repository: OrbitRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    FocusViewModel(repository) as T
            }
    }
}
