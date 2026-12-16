package com.example.greentime.views.limit

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.greentime.domain.model.AppCategory
import com.example.greentime.domain.model.AppLimit
import com.example.greentime.domain.model.ImpactCalculator
import com.example.greentime.domain.model.ImpactFactors
import com.example.greentime.domain.model.InstalledApp
import com.example.greentime.domain.model.LimitType
import com.example.greentime.domain.model.LimitUnit
import com.example.greentime.domain.model.TimeRange
import com.example.greentime.domain.repository.AppRepository
import com.example.greentime.domain.repository.AppLimitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class LimitUiState(
    val limits: List<AppLimit> = emptyList(),
    val installedApps: List<InstalledApp> = emptyList(),
    val isAddModalOpen: Boolean = false,
    val editingLimitId: String? = null,
    val selectedApp: InstalledApp? = null,
    val limitType: LimitType = LimitType.BLOCK,
    val limitUnit: LimitUnit = LimitUnit.HOURS,
    val thresholdInput: String = "2",
    val thresholdHoursInput: String = "2",
    val thresholdMinutesInput: String = "0",
    val exceededLimitIds: Set<String> = emptySet(),
    val appSearchQuery: String = "",
    val expandedLimitIds: Set<String> = emptySet()
) {
    val selectableApps: List<InstalledApp>
        get() {
            val query = appSearchQuery.trim().lowercase(Locale.ROOT)
            return installedApps
                .asSequence()
                .filterNot { it.label.equals(it.packageName, ignoreCase = true) }
                .filter {
                    query.isBlank() ||
                        it.label.lowercase(Locale.ROOT).contains(query) ||
                        it.packageName.lowercase(Locale.ROOT).contains(query)
                }
                .toList()
        }

    val isThresholdValid: Boolean
        get() = when (limitUnit) {
            LimitUnit.HOURS -> {
                val hours = thresholdHoursInput.toIntOrNull()
                val minutes = thresholdMinutesInput.toIntOrNull()
                hours != null && minutes != null && hours >= 0 && minutes in 0..59 &&
                    (hours > 0 || minutes > 0)
            }
            LimitUnit.GRAMS_CO2 -> thresholdInput.toFloatOrNull()?.let { it > 0f } == true
        }
}

@HiltViewModel
class LimitViewModel @Inject constructor(
    private val repository: AppRepository,
    private val limitRepository: AppLimitRepository,
    private val impactCalculator: ImpactCalculator,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(LimitUiState())
    val state: StateFlow<LimitUiState> = _state.asStateFlow()

    init {
        loadInstalledApps()
        _state.update { it.copy(limits = limitRepository.getLimits()) }
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            val apps = repository.getAllInstalledApps()
            val limits = limitRepository.getLimits()
            val usageByPackage = repository.getAppsWithUsage(TimeRange.today())
                .associateBy { it.app.packageName }
            val exceededIds = limits.filter { limit ->
                val usage = usageByPackage[limit.packageName]?.usage ?: return@filter false
                val exceeded = when (limit.thresholdUnit) {
                    LimitUnit.HOURS ->
                        usage.foregroundTimeMs > limit.thresholdValue * 3_600_000L
                    LimitUnit.GRAMS_CO2 -> {
                        impactCalculator.calculate(
                            usage.foregroundTimeMs,
                            usage.totalBytes,
                            AppCategory.OTHER,
                            ImpactFactors()
                        ).co2Kg * 1000.0 > limit.thresholdValue
                    }
                }
                exceeded
            }.mapTo(mutableSetOf()) { it.id }
            _state.update {
                it.copy(
                    installedApps = apps.filterNot { app ->
                        app.packageName == context.packageName
                    },
                    limits = limits,
                    exceededLimitIds = exceededIds
                )
            }
        }
    }

    fun openAddModal() {
        _state.update {
            it.copy(
                isAddModalOpen = true,
                editingLimitId = null,
                selectedApp = null,
                limitType = LimitType.BLOCK,
                limitUnit = LimitUnit.HOURS,
                thresholdInput = "2",
                thresholdHoursInput = "2",
                thresholdMinutesInput = "0",
                appSearchQuery = ""
            )
        }
    }

    fun openEditModal(limit: AppLimit) {
        val app = _state.value.installedApps.find { it.packageName == limit.packageName }
            ?: InstalledApp(packageName = limit.packageName, label = limit.appName, uid = 0, isSystemApp = false, category = AppCategory.OTHER)
        val totalMinutes = if (limit.thresholdUnit == LimitUnit.HOURS) {
            (limit.thresholdValue * 60).toInt()
        } else {
            120
        }
        _state.update {
            it.copy(
                isAddModalOpen = true,
                editingLimitId = limit.id,
                selectedApp = app,
                limitType = limit.type,
                limitUnit = limit.thresholdUnit,
                thresholdInput = limit.thresholdValue.toString(),
                thresholdHoursInput = (totalMinutes / 60).toString(),
                thresholdMinutesInput = (totalMinutes % 60).toString(),
                appSearchQuery = ""
            )
        }
    }

    fun closeAddModal() {
        _state.update { it.copy(isAddModalOpen = false, editingLimitId = null) }
    }

    fun selectApp(app: InstalledApp) {
        if (app.isSystemApp || app.packageName == context.packageName) return
        _state.update { it.copy(selectedApp = app) }
    }

    fun chooseAnotherApp() {
        _state.update { it.copy(selectedApp = null, appSearchQuery = "") }
    }

    fun setAppSearchQuery(query: String) {
        _state.update { it.copy(appSearchQuery = query) }
    }

    fun setLimitType(type: LimitType) {
        _state.update { it.copy(limitType = type) }
    }

    fun updateLimitType(limitId: String, type: LimitType) {
        val limit = _state.value.limits.firstOrNull { it.id == limitId } ?: return
        val updatedLimit = limit.copy(type = type)
        limitRepository.saveLimit(updatedLimit)
        _state.update {
            it.copy(limits = it.limits.map { current ->
                if (current.id == limitId) updatedLimit else current
            })
        }
    }

    fun toggleLimitExpanded(limitId: String) {
        _state.update { current ->
            val expandedIds = if (limitId in current.expandedLimitIds) {
                current.expandedLimitIds - limitId
            } else {
                current.expandedLimitIds + limitId
            }
            current.copy(expandedLimitIds = expandedIds)
        }
    }

    fun setLimitEnabled(limitId: String, enabled: Boolean) {
        val limit = _state.value.limits.firstOrNull { it.id == limitId } ?: return
        val updatedLimit = limit.copy(isEnabled = enabled)
        limitRepository.saveLimit(updatedLimit)
        _state.update {
            it.copy(limits = it.limits.map { current ->
                if (current.id == limitId) updatedLimit else current
            })
        }
    }

    fun setLimitUnit(unit: LimitUnit) {
        _state.update { it.copy(limitUnit = unit) }
    }

    fun setThreshold(input: String) {
        _state.update { it.copy(thresholdInput = input) }
    }

    fun setThresholdHours(input: String) {
        if (input.all { it in '0'..'9' }) {
            _state.update { it.copy(thresholdHoursInput = input) }
        }
    }

    fun setThresholdMinutes(input: String) {
        if (input.all { it in '0'..'9' }) {
            _state.update { it.copy(thresholdMinutesInput = input) }
        }
    }

    fun saveLimit() {
        val app = _state.value.selectedApp ?: return
        if (_state.value.editingLimitId == null && app.isSystemApp) return
        val currentState = _state.value
        if (!currentState.isThresholdValid) return
        val value = when (currentState.limitUnit) {
            LimitUnit.HOURS ->
                currentState.thresholdHoursInput.toFloat() +
                    currentState.thresholdMinutesInput.toFloat() / 60f
            LimitUnit.GRAMS_CO2 -> currentState.thresholdInput.toFloat()
        }
        val editingId = _state.value.editingLimitId

        if (editingId != null) {
            val updatedLimit = _state.value.limits
                .firstOrNull { it.id == editingId }
                ?.copy(
                    packageName = app.packageName,
                    appName = app.label,
                    type = _state.value.limitType,
                    thresholdValue = value,
                    thresholdUnit = _state.value.limitUnit
                )
                ?: return
            limitRepository.saveLimit(updatedLimit)
            _state.update {
                it.copy(
                    limits = it.limits.map { limit ->
                        if (limit.id == editingId) updatedLimit else limit
                    },
                    isAddModalOpen = false,
                    editingLimitId = null
                )
            }
        } else {
            val newLimit = AppLimit(
                packageName = app.packageName,
                appName = app.label,
                type = _state.value.limitType,
                thresholdValue = value,
                thresholdUnit = _state.value.limitUnit
            )
            limitRepository.saveLimit(newLimit)
            _state.update {
                it.copy(
                    limits = it.limits + newLimit,
                    isAddModalOpen = false
                )
            }
        }
        loadInstalledApps()
    }

    fun deleteLimit(limitId: String) {
        limitRepository.deleteLimit(limitId)
        _state.update {
            it.copy(limits = it.limits.filterNot { limit -> limit.id == limitId })
        }
    }

    suspend fun loadIcon(packageName: String) = repository.getAppIcon(packageName)
}
