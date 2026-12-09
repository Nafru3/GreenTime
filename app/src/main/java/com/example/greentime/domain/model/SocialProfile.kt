package com.example.greentime.domain.model

data class SocialAccount(
    val uid: String,
    val username: String
)

data class SocialProfile(
    val uid: String,
    val username: String,
    val co2Kg: Double,
    val waterLiters: Double,
    val energyKwh: Double,
    val treeDays: Double
)
