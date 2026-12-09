package com.example.greentime.views.stats

import android.graphics.drawable.Drawable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.ImpactFactors
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val repository: AppRepository,
    private val calculator: ImpactCalculator
) : ViewModel() {

    private val _state = MutableStateFlow(StatsUiState())
    val state = _state.asStateFlow()

    private val factors = ImpactFactors()

    fun loadStats(days: Int = 7) = viewModelScope.launch {
        _state.update { it.copy(isLoading = true) }
        if (!repository.hasUsagePermission()) {
            _state.update { it.copy(isLoading = false) }
            return@launch
        }

        val today = TimeRange.today()
        val dayMs = 24L * 3_600_000L

        val (numSteps, stepDays) = when (days) {
            7 -> 7 to 1
            30 -> 10 to 3
            180 -> 6 to 30
            else -> 7 to 1
        }

        val dailyCo2List = mutableListOf<Float>()
        val chartLabels = mutableListOf<String>()

        class AppAccumulator(
            val packageName: String,
            val label: String,
            var co2Kg: Double = 0.0
        )

        val appMap = mutableMapOf<String, AppAccumulator>()

        for (step in (numSteps - 1) downTo 0) {
            val startMs = today.startMs - ((step + 1) * stepDays - 1) * dayMs
            val endMs = if (step == 0) System.currentTimeMillis() else today.startMs - (step * stepDays - 1) * dayMs
            val range = TimeRange(startMs, endMs)

            val appsWithUsage = repository.getAppsWithUsage(range)
            var stepCo2 = 0.0

            for (item in appsWithUsage) {
                val impact = calculator.calculate(
                    foregroundTimeMs = item.usage.foregroundTimeMs,
                    totalBytes = item.usage.totalBytes,
                    category = item.app.category,
                    f = factors
                )
                stepCo2 += impact.co2Kg

                val acc = appMap.getOrPut(item.app.packageName) {
                    AppAccumulator(item.app.packageName, item.app.label)
                }
                acc.co2Kg += impact.co2Kg
            }

            dailyCo2List.add((stepCo2 * 1000.0).toFloat())

            val stepTimeMs = today.startMs - step * stepDays * dayMs + 12 * 3_600_000L
            val cal = Calendar.getInstance().apply { timeInMillis = stepTimeMs }
            val label = when (days) {
                7 -> {
                    val raw = SimpleDateFormat("EEE", Locale.FRENCH).format(cal.time)
                    raw.replace(".", "").lowercase()
                }
                30 -> {
                    (chartLabels.size + 1).toString()
                }
                180 -> {
                    val raw = SimpleDateFormat("MMM", Locale.FRENCH).format(cal.time)
                    raw.replace(".", "").lowercase()
                }
                else -> SimpleDateFormat("dd/MM", Locale.FRENCH).format(cal.time)
            }
            chartLabels.add(label)
        }

        val totalCo2Kg = appMap.values.sumOf { it.co2Kg }

        val appStats = appMap.values
            .map { acc ->
                val percent = if (totalCo2Kg > 0) ((acc.co2Kg / totalCo2Kg) * 100).toInt() else 0
                AppStatItem(
                    packageName = acc.packageName,
                    label = acc.label,
                    percent = percent,
                    co2Kg = acc.co2Kg
                )
            }
            .filter { it.co2Kg > 0 }
            .sortedByDescending { it.co2Kg }

        _state.update {
            it.copy(
                isLoading = false,
                totalCo2Kg = totalCo2Kg,
                dailyCo2List = dailyCo2List,
                chartLabels = chartLabels,
                appStats = appStats
            )
        }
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
}
