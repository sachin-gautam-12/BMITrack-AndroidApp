package com.ivinnovations.bmitrack.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_records")
data class WeightRecordEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val weightKg: Double,
    val displayWeight: Double,
    val unit: String,
    val recordedAt: Long
)
