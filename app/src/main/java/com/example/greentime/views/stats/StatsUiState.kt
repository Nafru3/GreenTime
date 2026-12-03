package com.example.greentime.views.stats

import com.example.greentime.domain.model.AppUsage

data class StatsUiState(
    val selectedIndex: Int = 0,
    val appUsages: List<AppUsage> = emptyList(),
    val usageDays: List<List<AppUsage>> = emptyList(),
    val isLoading: Boolean = false
)
