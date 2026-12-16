package com.example.greentime.views.apps

data class AppDetailsUiState(
    val app: AppImpactUi? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
