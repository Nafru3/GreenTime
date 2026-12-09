package com.example.greentime.views.challenges

data class ChallengeDayUi(
    val label: String,
    val date: String,
    val isToday: Boolean,
    val isCompleted: Boolean
)

data class ChallengeUiState(
    val todayCo2Kg: Double = 0.0,
    val dailyLimitKg: Double = 1.5,
    val streakDays: Int = 0,
    val weekDays: List<ChallengeDayUi> = emptyList(),
    val isLoading: Boolean = false,
    val needsPermission: Boolean = false,
    val errorMessage: String? = null
) {
    val isUnderLimit: Boolean
        get() = todayCo2Kg <= dailyLimitKg

    val dailyProgress: Float
        get() = (todayCo2Kg / dailyLimitKg).toFloat().coerceIn(0f, 1f)
}
