package com.example.greentime.views.apps

data class AppImpactUi(
    val packageName: String,
    val label: String,
    val share: Float,
    val co2Kg: Double,
    val energyKwh: Double,
    val waterLiters: Double,
    val treeDays: Double,
    val foregroundTimeMs: Long,
    val totalBytes: Long
)
