package com.ivinnovations.bmitrack

import com.ivinnovations.bmitrack.domain.model.HeightUnit
import com.ivinnovations.bmitrack.domain.model.WeightUnit
import com.ivinnovations.bmitrack.domain.usecase.UnitConversionUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConversionUseCaseTest {

    private val useCase = UnitConversionUseCase()

    @Test
    fun `lbs to canonical kg`() {
        assertEquals(45.36, useCase.toCanonicalWeightKg(100.0, WeightUnit.LBS), 0.01)
    }

    @Test
    fun `kg stays canonical`() {
        assertEquals(70.0, useCase.toCanonicalWeightKg(70.0, WeightUnit.KG), 0.001)
    }

    @Test
    fun `inches to canonical cm`() {
        assertEquals(177.8, useCase.toCanonicalHeightCm(70.0, HeightUnit.INCHES), 0.01)
    }

    @Test
    fun `cm stays canonical`() {
        assertEquals(175.0, useCase.toCanonicalHeightCm(175.0, HeightUnit.CM), 0.001)
    }

    @Test
    fun `round trip kg to lbs and back`() {
        val kg = 70.0
        val lbs = useCase.fromCanonicalWeightKg(kg, WeightUnit.LBS)
        val backToKg = useCase.toCanonicalWeightKg(lbs, WeightUnit.LBS)
        assertEquals(kg, backToKg, 0.0001)
    }
}
