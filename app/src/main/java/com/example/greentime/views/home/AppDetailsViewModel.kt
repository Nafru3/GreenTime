package com.example.greentime.views.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.ImpactFactors
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppDetailsUiState(
    val app: AppImpactUi? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    private val repository: AppRepository,
    private val calculator: ImpactCalculator
) : ViewModel() {

    private val _state = MutableStateFlow(AppDetailsUiState())
    val state = _state.asStateFlow()
    private val factors = ImpactFactors()

    fun load(packageName: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                if (!repository.hasUsagePermission()) {
                    _state.update {
                        it.copy(isLoading = false, errorMessage = "L'accès aux statistiques d'utilisation n'est pas autorisé.")
                    }
                    return@launch
                }

                val appsWithUsage = repository.getAppsWithUsage(TimeRange.today())
                val appWithUsage = appsWithUsage.firstOrNull { it.app.packageName == packageName }
                if (appWithUsage == null) {
                    _state.update {
                        it.copy(isLoading = false, errorMessage = "Aucune donnée d'utilisation trouvée pour cette application aujourd'hui.")
                    }
                    return@launch
                }

                val impact = calculator.calculate(
                    foregroundTimeMs = appWithUsage.usage.foregroundTimeMs,
                    totalBytes = appWithUsage.usage.totalBytes,
                    category = appWithUsage.app.category,
                    f = factors
                )
                val totalCo2 = appsWithUsage.sumOf { item ->
                    calculator.calculate(
                        foregroundTimeMs = item.usage.foregroundTimeMs,
                        totalBytes = item.usage.totalBytes,
                        category = item.app.category,
                        f = factors
                    ).co2Kg
                }

                _state.update {
                    it.copy(
                        app = AppImpactUi(
                            packageName = appWithUsage.app.packageName,
                            label = appWithUsage.app.label,
                            share = if (totalCo2 > 0) (impact.co2Kg / totalCo2).toFloat() else 0f,
                            co2Kg = impact.co2Kg,
                            energyKwh = impact.energyKwh,
                            waterLiters = impact.waterLiters,
                            treeDays = impact.treeDays,
                            foregroundTimeMs = appWithUsage.usage.foregroundTimeMs,
                            totalBytes = appWithUsage.usage.totalBytes
                        ),
                        isLoading = false
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Impossible de charger les détails de cette application."
                    )
                }
            }
        }
    }

    suspend fun loadIcon(packageName: String) = repository.getAppIcon(packageName)
}
