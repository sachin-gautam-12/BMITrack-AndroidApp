package com.ivinnovations.bmitrack.domain.usecase

/** Result of any single-field validation. */
data class ValidationResult(val isValid: Boolean, val errorMessage: String? = null)

/**
 * Central place for every field-level validation rule in the app, so no
 * screen re-implements its own regex/range checks (per assignment requirement
 * of "reusable validation utilities").
 */
object Validators {

    fun name(value: String): ValidationResult {
        if (value.trim().isEmpty()) return ValidationResult(false, "Name cannot be empty")
        if (value.trim().length < 2) return ValidationResult(false, "Name is too short")
        return ValidationResult(true)
    }

    fun email(value: String): ValidationResult {
        if (value.trim().isEmpty()) return ValidationResult(false, "Email cannot be empty")
        val regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        if (!regex.matches(value.trim())) return ValidationResult(false, "Enter a valid email address")
        return ValidationResult(true)
    }

    fun password(value: String): ValidationResult {
        if (value.isEmpty()) return ValidationResult(false, "Password cannot be empty")
        if (value.length < 8) return ValidationResult(false, "Password must be at least 8 characters")
        val hasLetter = value.any { it.isLetter() }
        val hasDigit = value.any { it.isDigit() }
        if (!hasLetter || !hasDigit) {
            return ValidationResult(false, "Password must contain letters and numbers")
        }
        return ValidationResult(true)
    }

    fun confirmPassword(password: String, confirm: String): ValidationResult {
        if (confirm.isEmpty()) return ValidationResult(false, "Please confirm your password")
        if (password != confirm) return ValidationResult(false, "Passwords do not match")
        return ValidationResult(true)
    }

    /** weightValue is in whatever unit the user is currently entering (kg or lbs). */
    fun weight(rawInput: String, isKg: Boolean): ValidationResult {
        if (rawInput.trim().isEmpty()) return ValidationResult(false, "Weight cannot be empty")
        val value = rawInput.trim().toDoubleOrNull()
            ?: return ValidationResult(false, "Weight must be a valid number")
        if (value <= 0.0) return ValidationResult(false, "Weight must be greater than 0")
        val range = if (isKg) 20.0..300.0 else 44.0..660.0
        if (value !in range) {
            val unitLabel = if (isKg) "kg" else "lbs"
            return ValidationResult(false, "Enter a realistic weight (${range.start.toInt()}-${range.endInclusive.toInt()} $unitLabel)")
        }
        return ValidationResult(true)
    }

    /** heightValue is in whatever unit the user is currently entering (cm or inches). */
    fun height(rawInput: String, isCm: Boolean): ValidationResult {
        if (rawInput.trim().isEmpty()) return ValidationResult(false, "Height cannot be empty")
        val value = rawInput.trim().toDoubleOrNull()
            ?: return ValidationResult(false, "Height must be a valid number")
        if (value <= 0.0) return ValidationResult(false, "Height must be greater than 0")
        val range = if (isCm) 50.0..250.0 else 20.0..98.0
        if (value !in range) {
            val unitLabel = if (isCm) "cm" else "inches"
            return ValidationResult(false, "Enter a realistic height (${range.start.toInt()}-${range.endInclusive.toInt()} $unitLabel)")
        }
        return ValidationResult(true)
    }
}
