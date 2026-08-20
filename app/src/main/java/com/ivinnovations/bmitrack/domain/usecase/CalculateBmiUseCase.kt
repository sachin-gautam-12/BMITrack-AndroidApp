package com.ivinnovations.bmitrack.domain.usecase

import com.ivinnovations.bmitrack.domain.model.BmiCategory
import kotlin.math.roundToInt

/**
 * The single source of truth for BMI math in the app. Every screen that needs
 * a BMI value (dashboard, onboarding preview, settings, profile cards) goes
 * through here — never duplicated inline.
 *
 * BMI = weight(kg) / height(m)^2
 * lbs -> kg: kg = lbs * 0.45359237
 * inches -> m: m = inches * 0.0254
 * cm -> m: m = cm / 100
 */
class CalculateBmiUseCase {

    data class BmiResult(val bmi: Double, val category: BmiCategory)

    operator fun invoke(weightKg: Double, heightCm: Double): BmiResult {
        if (weightKg <= 0.0 || heightCm <= 0.0) {
            return BmiResult(0.0, BmiCategory.UNDERWEIGHT)
        }
        val heightM = heightCm / 100.0
        val rawBmi = weightKg / (heightM * heightM)
        val rounded = (rawBmi * 10.0).roundToInt() / 10.0
        return BmiResult(rounded, BmiCategory.fromBmi(rounded))
    }

    fun lbsToKg(lbs: Double): Double = lbs * 0.45359237
    fun kgToLbs(kg: Double): Double = kg / 0.45359237

    fun inchesToCm(inches: Double): Double = inches * 2.54
    fun cmToInches(cm: Double): Double = cm / 2.54
}
