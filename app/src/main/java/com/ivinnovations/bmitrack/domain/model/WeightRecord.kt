package com.ivinnovations.bmitrack.domain.model

data class WeightRecord(
    val id: String,
    val profileId: String,
    val weightKg: Double,
    val displayWeight: Double,
    val unit: WeightUnit,
    val recordedAt: Long = System.currentTimeMillis()
)
