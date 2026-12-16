package com.example.greentime.views.challenges

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greentime.data.local.ChallengeProgressStore
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val repository: AppRepository,
    private val calculator: ImpactCalculator,
    private val progressStore: ChallengeProgressStore
) : ViewModel() {

    private val _state = MutableStateFlow(ChallengeUiState())
    val state = _state.asStateFlow()
    private var loadJob: Job? = null

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                if (!repository.hasUsagePermission()) {
                    _state.update {
                        it.copy(isLoading = false, needsPermission = true)
                    }
                    return@launch
                }

                val today = Calendar.getInstance()
                val todayKey = formatDayKey(today)
                val todayCo2Kg = repository.getAppsWithUsage(TimeRange.today()).sumOf { item ->
                    calculator.calculate(
                        foregroundTimeMs = item.usage.foregroundTimeMs,
                        totalBytes = item.usage.totalBytes,
                        category = item.app.category
                    ).co2Kg
                }
                val isUnderLimit = todayCo2Kg <= DAILY_LIMIT_KG

                progressStore.setDayCompleted(todayKey, isUnderLimit)
                val completedDays = progressStore.completedDays()
                val weekDays = createWeekDays(today, completedDays)

                _state.update {
                    it.copy(
                        todayCo2Kg = todayCo2Kg,
                        dailyLimitKg = DAILY_LIMIT_KG,
                        streakDays = if (isUnderLimit) calculateStreak(today, completedDays) else 0,
                        weekDays = weekDays,
                        isLoading = false,
                        needsPermission = false
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Impossible de charger ton défi. Réessaie dans un instant."
                    )
                }
            }
        }
    }

    private fun calculateStreak(today: Calendar, completedDays: Set<String>): Int {
        val cursor = today.clone() as Calendar
        var streak = 0
        while (formatDayKey(cursor) in completedDays) {
            streak++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    private fun createWeekDays(today: Calendar, completedDays: Set<String>): List<ChallengeDayUi> {
        val monday = today.clone() as Calendar
        val daysSinceMonday =
            (monday.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + DAYS_IN_WEEK) % DAYS_IN_WEEK
        monday.add(Calendar.DAY_OF_YEAR, -daysSinceMonday)

        return (0 until DAYS_IN_WEEK).map { offset ->
            val day = monday.clone() as Calendar
            day.add(Calendar.DAY_OF_YEAR, offset)
            val key = formatDayKey(day)
            ChallengeDayUi(
                label = WEEKDAY_LABELS[offset],
                date = day.get(Calendar.DAY_OF_MONTH).toString(),
                isToday = key == formatDayKey(today),
                isCompleted = key in completedDays
            )
        }
    }

    private fun formatDayKey(calendar: Calendar): String =
        SimpleDateFormat(DAY_KEY_FORMAT, Locale.ROOT).format(calendar.time)

    private companion object {
        const val DAILY_LIMIT_KG = 1.5
        const val DAYS_IN_WEEK = 7
        const val DAY_KEY_FORMAT = "yyyy-MM-dd"
        val WEEKDAY_LABELS = listOf("L", "M", "M", "J", "V", "S", "D")
    }
}
