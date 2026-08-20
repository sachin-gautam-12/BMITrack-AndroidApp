package com.ivinnovations.bmitrack.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val name: String,
    val weightKg: Double,
    val heightCm: Double,
    val gender: String,
    val preferredWeightUnit: String,
    val preferredHeightUnit: String,
    val createdAt: Long,
    val updatedAt: Long
)
