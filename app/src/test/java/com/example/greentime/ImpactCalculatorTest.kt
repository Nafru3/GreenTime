package com.example.greentime

import com.example.greentime.domain.model.AppCategory
import com.example.greentime.domain.model.ImpactCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class ImpactCalculatorTest {

    private val calculator = ImpactCalculator()

    @Test
    fun calculate_estimatesElectricityCarbonAndWater() {
        val impact = calculator.calculate(
            foregroundTimeMs = 60 * 60 * 1_000L,
            totalBytes = 1_000_000_000L,
            category = AppCategory.SOCIAL
        )

        assertEquals(0.1015, impact.energyKwh, 0.0000001)
        assertEquals(0.045003, impact.co2Kg, 0.0000001)
        assertEquals(0.234, impact.waterLiters, 0.0000001)
        assertEquals(impact.co2Kg / (20.0 / 365.0), impact.treeDays, 0.0000001)
    }

    @Test
    fun calculate_zeroUsageProducesZeroImpact() {
        val impact = calculator.calculate(
            foregroundTimeMs = 0,
            totalBytes = 0,
            category = AppCategory.OTHER
        )

        assertEquals(0.0, impact.energyKwh, 0.0)
        assertEquals(0.0, impact.co2Kg, 0.0)
        assertEquals(0.0, impact.waterLiters, 0.0)
        assertEquals(0.0, impact.treeDays, 0.0)
    }
}
