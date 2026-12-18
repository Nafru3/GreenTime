package com.example.greentime.views.stats

data class AppStatItem(
    val packageName: String,
    val label: String,
    val percent: Int,
    val co2Kg: Double
)

data class StatsUiState(
    val selectedIndex: Int = 0,
    val totalCo2Kg: Double = 0.0,
    val dailyCo2List: List<Float> = emptyList(),
    val chartLabels: List<String> = emptyList(),
    val appStats: List<AppStatItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
