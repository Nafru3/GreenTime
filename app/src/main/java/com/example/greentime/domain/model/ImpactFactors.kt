package com.example.greentime.domain.model

import jakarta.inject.Inject

data class ImpactFactors(
    // --- Énergie ---
    val networkKwhPerGb: Double = 0.1,            // TODO source (mobile+fixe, Go décimal)
    val datacenterShareOfNetworkKwh: Double = 0.3, // TODO hypothèse: part de networkKwhPerGb due aux serveurs

    // --- Carbone (g CO2e / kWh) ---
    val deviceGridGCo2PerKwh: Double = 2.0,       // TODO source (Hydro-Québec, vérifier l'année)
    val networkGridGCo2PerKwh: Double = 450.0,    // TODO source (moyenne mondiale)

    // --- Eau (L / kWh, consommation et non prélèvement) ---
    val deviceGridEwifLPerKwh: Double = 0.0,      // TODO source (EWIF local; dépend du traitement de l'hydro)
    val networkGridEwifLPerKwh: Double = 1.8,     // TODO source (EWIF moyen mondial)
    val datacenterWueLPerKwh: Double = 1.8,       // TODO source (WUE du fournisseur cloud)

    // --- Fabrication allouée par heure d'usage ---
    val deviceManufacturingGCo2PerHour: Double = 14.0, // TODO ~60 kg / (3 ans x 4 h/j)
    val deviceManufacturingWaterLPerHour: Double = 0.0, // TODO source

    // --- Équivalence ---
    val treeAbsorptionKgCo2PerYear: Double = 20.0 // TODO source
) {
    /** Puissance moyenne du téléphone (W) selon la catégorie. TODO source / mesure. */
    fun devicePowerWatts(category: AppCategory): Double = when (category) {
        AppCategory.GAME -> 2.5
        AppCategory.VIDEO -> 2.0
        AppCategory.SOCIAL -> 1.5
        AppCategory.AUDIO -> 0.8
        else -> 1.2
    }
}

class ImpactCalculator @Inject constructor() {

    private val factors = ImpactFactors()

    fun calculate(
        foregroundTimeMs: Long,
        totalBytes: Long,
        category: AppCategory,
        f: ImpactFactors = factors
    ): EnvironmentalImpact {
        val hours = foregroundTimeMs / 3_600_000.0
        val gigabytes = totalBytes / 1_000_000_000.0

        // Énergie
        val deviceKwh = hours * f.devicePowerWatts(category) / 1000.0
        val networkKwh = gigabytes * f.networkKwhPerGb
        val datacenterKwh = networkKwh * f.datacenterShareOfNetworkKwh
        val totalKwh = deviceKwh + networkKwh

        // CO2e (kg) : téléphone = réseau local, réseau + datacenters = moyenne mondiale
        val usageCo2Kg = (deviceKwh * f.deviceGridGCo2PerKwh +
                networkKwh * f.networkGridGCo2PerKwh) / 1000.0

        // Eau (L) : EWIF sur toute l'électricité, WUE uniquement sur la part datacenter
        val usageWater = deviceKwh * f.deviceGridEwifLPerKwh +
                networkKwh * f.networkGridEwifLPerKwh +
                datacenterKwh * f.datacenterWueLPerKwh

        val treeDays = usageCo2Kg / (f.treeAbsorptionKgCo2PerYear / 365.0)

        return EnvironmentalImpact(
            energyKwh = totalKwh,
            co2Kg = usageCo2Kg,
            waterLiters = usageWater,
            treeDays = treeDays
        )
    }
}