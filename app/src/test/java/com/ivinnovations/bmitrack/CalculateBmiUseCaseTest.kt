package com.ivinnovations.bmitrack

import com.ivinnovations.bmitrack.domain.model.BmiCategory
import com.ivinnovations.bmitrack.domain.usecase.CalculateBmiUseCase
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CalculateBmiUseCaseTest {

    private lateinit var useCase: CalculateBmiUseCase

    @Before
    fun setUp() {
        useCase = CalculateBmiUseCase()
    }

    @Test
    fun `bmi calculation with kg and cm`() {
        // 70kg, 175cm -> BMI ~22.9
        val result = useCase(weightKg = 70.0, heightCm = 175.0)
        assertEquals(22.9, result.bmi, 0.05)
        assertEquals(BmiCategory.NORMAL, result.category)
    }

    @Test
    fun `bmi calculation with converted lbs and inches`() {
        // 154 lbs (~69.85kg), 68.9 inches (~175cm)
        val weightKg = useCase.lbsToKg(154.0)
        val heightCm = useCase.inchesToCm(68.9)
        val result = useCase(weightKg, heightCm)
        assertEquals(22.8, result.bmi, 0.3)
    }

    @Test
    fun `boundary underweight to normal`() {
        // BMI exactly 18.5 should be Normal (inclusive lower bound)
        val heightM = 1.75
        val weightForBmi185 = 18.5 * heightM * heightM
        val result = useCase(weightForBmi185, 175.0)
        assertEquals(BmiCategory.NORMAL, result.category)
    }

    @Test
    fun `boundary normal to overweight`() {
        val heightM = 1.75
        val weightForBmi25 = 25.0 * heightM * heightM
        val result = useCase(weightForBmi25, 175.0)
        assertEquals(BmiCategory.OVERWEIGHT, result.category)
    }

    @Test
    fun `boundary overweight to obese`() {
        val heightM = 1.75
        val weightForBmi30 = 30.0 * heightM * heightM
        val result = useCase(weightForBmi30, 175.0)
        assertEquals(BmiCategory.OBESE, result.category)
    }

    @Test
    fun `clearly underweight case`() {
        val result = useCase(weightKg = 45.0, heightCm = 175.0)
        assertEquals(BmiCategory.UNDERWEIGHT, result.category)
    }

    @Test
    fun `clearly obese case`() {
        val result = useCase(weightKg = 110.0, heightCm = 170.0)
        assertEquals(BmiCategory.OBESE, result.category)
    }

    @Test
    fun `different height with same weight yields different bmi`() {
        val shorter = useCase(weightKg = 80.0, heightCm = 160.0)
        val taller = useCase(weightKg = 80.0, heightCm = 190.0)
        assert(shorter.bmi > taller.bmi)
    }

    @Test
    fun `zero or negative inputs return safe default`() {
        val result = useCase(weightKg = 0.0, heightCm = 175.0)
        assertEquals(0.0, result.bmi, 0.001)
    }

    @Test
    fun `lbs to kg conversion is accurate`() {
        assertEquals(45.359237, useCase.lbsToKg(100.0), 0.0001)
    }

    @Test
    fun `inches to cm conversion is accurate`() {
        assertEquals(177.8, useCase.inchesToCm(70.0), 0.01)
    }
}
