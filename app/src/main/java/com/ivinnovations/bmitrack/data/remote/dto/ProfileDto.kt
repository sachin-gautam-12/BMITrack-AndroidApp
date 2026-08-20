package com.ivinnovations.bmitrack.data.remote.dto

/** Firestore document shape for: users/{accountId}/profiles/{profileId} */
data class ProfileDto(
    val id: String = "",
    val accountId: String = "",
    val name: String = "",
    val weightKg: Double = 0.0,
    val heightCm: Double = 0.0,
    val gender: String = "OTHER",
    val preferredWeightUnit: String = "KG",
    val preferredHeightUnit: String = "CM",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)
