package com.example.greentime.views.stats

import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class AppAccumulator(
    val packageName: String,
    val label: String,
    var co2Kg: Double = 0.0
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: AppRepository,
    private val calculator: ImpactCalculator
) : ViewModel() {

    private val _state = MutableStateFlow(StatsUiState())
    val state = _state.asStateFlow()
    private var loadJob: Job? = null

    fun loadStats(days: Int = 7, showLoading: Boolean = true) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _state.update {
                it.copy(isLoading = showLoading || it.isLoading, errorMessage = null)
            }
            try {
                if (!repository.hasUsagePermission()) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "L'accès aux statistiques d'utilisation n'est pas autorisé."
                        )
                    }
                    return@launch
                }

                val periodDays = if (days in SUPPORTED_PERIODS) days else DEFAULT_PERIOD
                val today = TimeRange.today()
                val (numSteps, stepDays) = when (periodDays) {
                    WEEK_PERIOD -> WEEK_STEPS
                    MONTH_PERIOD -> MONTH_STEPS
                    HALF_YEAR_PERIOD -> HALF_YEAR_STEPS
                    else -> WEEK_STEPS
                }

                val dailyCo2List = mutableListOf<Float>()
                val chartLabels = mutableListOf<String>()
                val appMap = mutableMapOf<String, AppAccumulator>()

                for (step in (numSteps - 1) downTo 0) {
                    val startMs = today.startMs - ((step + 1) * stepDays - 1) * DAY_MS
                    val endMs = if (step == 0) System.currentTimeMillis()
                    else today.startMs - (step * stepDays - 1) * DAY_MS
                    val appsWithUsage = repository.getAppsWithUsage(TimeRange(startMs, endMs))
                    var stepCo2Kg = 0.0

                    for (item in appsWithUsage) {
                        val impact = calculator.calculate(
                            foregroundTimeMs = item.usage.foregroundTimeMs,
                            totalBytes = item.usage.totalBytes,
                            category = item.app.category
                        )
                        stepCo2Kg += impact.co2Kg
                        val accumulator = appMap.getOrPut(item.app.packageName) {
                            AppAccumulator(item.app.packageName, item.app.label)
                        }
                        accumulator.co2Kg += impact.co2Kg
                    }

                    dailyCo2List.add((stepCo2Kg * GRAMS_PER_KILOGRAM).toFloat())
                    val stepTimeMs = today.startMs - step * stepDays * DAY_MS + MIDDAY_MS
                    val date = Calendar.getInstance().apply { timeInMillis = stepTimeMs }.time
                    chartLabels.add(formatLabel(periodDays, chartLabels.size, date))
                }

                val totalCo2Kg = appMap.values.sumOf { it.co2Kg }
                val appStats = appMap.values
                    .map { app ->
                        AppStatItem(
                            packageName = app.packageName,
                            label = app.label,
                            percent = if (totalCo2Kg > 0) {
                                (app.co2Kg / totalCo2Kg * PERCENT_SCALE).toInt()
                            } else {
                                0
                            },
                            co2Kg = app.co2Kg
                        )
                    }
                    .filter { it.co2Kg > 0 }
                    .sortedByDescending { it.co2Kg }

                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        totalCo2Kg = totalCo2Kg,
                        dailyCo2List = dailyCo2List,
                        chartLabels = chartLabels,
                        appStats = appStats
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(isLoading = false, errorMessage = "Impossible de charger les statistiques.")
                }
            }
        }
    }

    private fun formatLabel(periodDays: Int, index: Int, date: java.util.Date): String =
        when (periodDays) {
            WEEK_PERIOD -> SimpleDateFormat("EEE", Locale.FRENCH)
                .format(date)
                .replace(".", "")
                .lowercase(Locale.FRENCH)
            MONTH_PERIOD -> (index + 1).toString()
            HALF_YEAR_PERIOD -> SimpleDateFormat("MMM", Locale.FRENCH)
                .format(date)
                .replace(".", "")
                .lowercase(Locale.FRENCH)
            else -> SimpleDateFormat("dd/MM", Locale.FRENCH).format(date)
        }

    fun setSelectedIndex(index: Int) {
        _state.update { it.copy(selectedIndex = index) }
        val days = when (index) {
            0 -> 7
            1 -> 30
            2 -> 180
            else -> 7
        }
        loadStats(days)
    }

    suspend fun loadIcon(packageName: String): Drawable? =
        repository.getAppIcon(packageName)

    private companion object {
        const val DAY_MS = 24L * 60L * 60L * 1000L
        const val MIDDAY_MS = 12L * 60L * 60L * 1000L
        const val GRAMS_PER_KILOGRAM = 1000.0
        const val PERCENT_SCALE = 100
        const val WEEK_PERIOD = 7
        const val MONTH_PERIOD = 30
        const val HALF_YEAR_PERIOD = 180
        const val DEFAULT_PERIOD = WEEK_PERIOD
        val SUPPORTED_PERIODS = setOf(WEEK_PERIOD, MONTH_PERIOD, HALF_YEAR_PERIOD)
        val WEEK_STEPS = 7 to 1
        val MONTH_STEPS = 10 to 3
        val HALF_YEAR_STEPS = 6 to 30
    }
}
