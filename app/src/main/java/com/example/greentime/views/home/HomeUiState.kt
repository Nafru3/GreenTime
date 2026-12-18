package com.example.greentime.views.home

import com.example.greentime.views.apps.AppImpactUi

data class HomeUiState(
    val isLoading: Boolean = true,
    val needsPermission: Boolean = false,
    val errorMessage: String? = null,
    val userName: String? = null,
    val co2Kg: Double = 0.0,
    val co2ChangePercent: Int? = null,    // négatif = baisse par rapport à hier
    val waterLiters: Double = 0.0,
    val energyKwh: Double = 0.0,
    val treeDays: Double = 0.0,
    val topApps: List<AppImpactUi> = emptyList()
)