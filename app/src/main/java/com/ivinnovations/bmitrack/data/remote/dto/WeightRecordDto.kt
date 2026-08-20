package com.ivinnovations.bmitrack.data.remote.dto

/** Firestore document shape for: users/{accountId}/profiles/{profileId}/weightHistory/{recordId} */
data class WeightRecordDto(
    val id: String = "",
    val profileId: String = "",
    val weightKg: Double = 0.0,
    val displayWeight: Double = 0.0,
    val unit: String = "KG",
    val recordedAt: Long = 0L
)
