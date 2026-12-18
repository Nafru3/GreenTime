package com.example.greentime.views.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greentime.domain.model.EnvironmentalImpact
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppRepository
import com.example.greentime.domain.repository.SocialRepository
import com.example.greentime.views.apps.AppImpactUi
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: AppRepository,
    private val calculator: ImpactCalculator,
    private val socialRepository: SocialRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()
    private var loadJob: Job? = null

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val account = try {
                socialRepository.currentAccount()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.w(TAG, "Impossible de charger le profil pour le message d'accueil.", exception)
                null
            }
            val userName = account?.username?.trim()?.takeIf { it.isNotBlank() }
            _state.update { it.copy(userName = userName) }

            _state.update {
                it.copy(isLoading = true, needsPermission = false, errorMessage = null)
            }
            try {
                if (!repository.hasUsagePermission()) {
                    _state.update {
                        it.copy(isLoading = false, needsPermission = true, errorMessage = null)
                    }
                    return@launch
                }

                val today = TimeRange.today()
                val yesterday = TimeRange(
                    startMs = today.startMs - DAY_MS,
                    endMs = today.startMs
                )

                val perApp = repository.getAppsWithUsage(today).map { item ->
                    item to calculator.calculate(
                        foregroundTimeMs = item.usage.foregroundTimeMs,
                        totalBytes = item.usage.totalBytes,
                        category = item.app.category
                    )
                }
                val total = perApp.fold(EnvironmentalImpact.ZERO) { acc, (_, impact) -> acc + impact }

                val yesterdayCo2 = repository.getAppsWithUsage(yesterday).sumOf { item ->
                    calculator.calculate(
                        foregroundTimeMs = item.usage.foregroundTimeMs,
                        totalBytes = item.usage.totalBytes,
                        category = item.app.category
                    ).co2Kg
                }
                val change = if (yesterdayCo2 > 0) {
                    ((total.co2Kg - yesterdayCo2) / yesterdayCo2 * 100).toInt()
                } else {
                    null
                }
                val topApps = perApp
                    .sortedByDescending { (_, impact) -> impact.co2Kg }
                    .take(TOP_APPS_COUNT)
                    .map { (item, impact) ->
                        AppImpactUi(
                            packageName = item.app.packageName,
                            label = item.app.label,
                            share = if (total.co2Kg > 0) (impact.co2Kg / total.co2Kg).toFloat() else 0f,
                            co2Kg = impact.co2Kg,
                            energyKwh = impact.energyKwh,
                            waterLiters = impact.waterLiters,
                            treeDays = impact.treeDays,
                            foregroundTimeMs = item.usage.foregroundTimeMs,
                            totalBytes = item.usage.totalBytes
                        )
                    }

                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        co2Kg = total.co2Kg,
                        co2ChangePercent = change,
                        waterLiters = total.waterLiters,
                        energyKwh = total.energyKwh,
                        treeDays = total.treeDays,
                        topApps = topApps
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _state.update {
                    it.copy(isLoading = false, errorMessage = "Impossible de charger les données d'utilisation.")
                }
            }
        }
    }

    suspend fun loadIcon(packageName: String) = repository.getAppIcon(packageName)

    private companion object {
        const val TAG = "HomeViewModel"
        const val DAY_MS = 24L * 60L * 60L * 1000L
        const val TOP_APPS_COUNT = 20
    }
}