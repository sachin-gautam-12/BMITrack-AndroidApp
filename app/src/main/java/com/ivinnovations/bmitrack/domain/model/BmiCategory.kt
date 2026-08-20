package com.ivinnovations.bmitrack.domain.model

/**
 * Standard adult BMI categories (WHO). Not intended as a medical diagnosis —
 * informational only, and is always displayed with that framing in the UI.
 */
enum class BmiCategory(val label: String) {
    UNDERWEIGHT("Underweight"),
    NORMAL("Normal Weight"),
    OVERWEIGHT("Overweight"),
    OBESE("Obese");

    companion object {
        fun fromBmi(bmi: Double): BmiCategory = when {
            bmi < 18.5 -> UNDERWEIGHT
            bmi < 25.0 -> NORMAL
            bmi < 30.0 -> OVERWEIGHT
            else -> OBESE
        }
    }
}
