package com.ivinnovations.bmitrack.domain.model

/**
 * A single tracked person under an authenticated account (multi-user support).
 * Weight/height are always stored canonically in kg / cm; the display unit is
 * only a UI preference layered on top.
 */
data class UserProfile(
    val id: String,
    val accountId: String,
    val name: String,
    val weightKg: Double,
    val heightCm: Double,
    val gender: Gender,
    val preferredWeightUnit: WeightUnit = WeightUnit.KG,
    val preferredHeightUnit: HeightUnit = HeightUnit.CM,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val bmi: Double
        get() {
            if (heightCm <= 0.0) return 0.0
            val heightM = heightCm / 100.0
            return weightKg / (heightM * heightM)
        }

    val bmiCategory: BmiCategory
        get() = BmiCategory.fromBmi(bmi)
}
