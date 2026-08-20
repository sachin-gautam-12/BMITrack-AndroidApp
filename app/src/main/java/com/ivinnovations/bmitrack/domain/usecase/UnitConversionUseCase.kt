package com.ivinnovations.bmitrack.domain.usecase

import com.ivinnovations.bmitrack.domain.model.HeightUnit
import com.ivinnovations.bmitrack.domain.model.WeightUnit

/**
 * Converts any user-entered weight/height (in whatever unit they picked) into
 * the canonical kg / cm values that are persisted and used for BMI math.
 */
class UnitConversionUseCase {

    fun toCanonicalWeightKg(value: Double, unit: WeightUnit): Double = when (unit) {
        WeightUnit.KG -> value
        WeightUnit.LBS -> value * 0.45359237
    }

    fun fromCanonicalWeightKg(kg: Double, unit: WeightUnit): Double = when (unit) {
        WeightUnit.KG -> kg
        WeightUnit.LBS -> kg / 0.45359237
    }

    fun toCanonicalHeightCm(value: Double, unit: HeightUnit): Double = when (unit) {
        HeightUnit.CM -> value
        HeightUnit.INCHES -> value * 2.54
    }

    fun fromCanonicalHeightCm(cm: Double, unit: HeightUnit): Double = when (unit) {
        HeightUnit.CM -> cm
        HeightUnit.INCHES -> cm / 2.54
    }
}
