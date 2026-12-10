package com.example.greentime.domain.model

import java.util.UUID

enum class LimitType {
    BLOCK,
    NOTIFY
}

enum class LimitUnit {
    HOURS,
    GRAMS_CO2
}

data class AppLimit(
    val id: String = UUID.randomUUID().toString(),
    val packageName: String,
    val appName: String,
    val type: LimitType,
    val thresholdValue: Float,
    val thresholdUnit: LimitUnit,
    val isEnabled: Boolean = true
)
