package com.ivinnovations.bmitrack.data.repository

import com.ivinnovations.bmitrack.data.local.entity.UserProfileEntity
import com.ivinnovations.bmitrack.data.local.entity.WeightRecordEntity
import com.ivinnovations.bmitrack.data.remote.dto.ProfileDto
import com.ivinnovations.bmitrack.data.remote.dto.WeightRecordDto
import com.ivinnovations.bmitrack.domain.model.Gender
import com.ivinnovations.bmitrack.domain.model.HeightUnit
import com.ivinnovations.bmitrack.domain.model.UserProfile
import com.ivinnovations.bmitrack.domain.model.WeightRecord
import com.ivinnovations.bmitrack.domain.model.WeightUnit

fun UserProfile.toEntity() = UserProfileEntity(
    id = id, accountId = accountId, name = name, weightKg = weightKg, heightCm = heightCm,
    gender = gender.name, preferredWeightUnit = preferredWeightUnit.name,
    preferredHeightUnit = preferredHeightUnit.name, createdAt = createdAt, updatedAt = updatedAt
)

fun UserProfileEntity.toDomain() = UserProfile(
    id = id, accountId = accountId, name = name, weightKg = weightKg, heightCm = heightCm,
    gender = runCatching { Gender.valueOf(gender) }.getOrDefault(Gender.OTHER),
    preferredWeightUnit = runCatching { WeightUnit.valueOf(preferredWeightUnit) }.getOrDefault(WeightUnit.KG),
    preferredHeightUnit = runCatching { HeightUnit.valueOf(preferredHeightUnit) }.getOrDefault(HeightUnit.CM),
    createdAt = createdAt, updatedAt = updatedAt
)

fun UserProfile.toDto() = ProfileDto(
    id = id, accountId = accountId, name = name, weightKg = weightKg, heightCm = heightCm,
    gender = gender.name, preferredWeightUnit = preferredWeightUnit.name,
    preferredHeightUnit = preferredHeightUnit.name, createdAt = createdAt, updatedAt = updatedAt
)

fun ProfileDto.toEntity() = UserProfileEntity(
    id = id, accountId = accountId, name = name, weightKg = weightKg, heightCm = heightCm,
    gender = gender, preferredWeightUnit = preferredWeightUnit,
    preferredHeightUnit = preferredHeightUnit, createdAt = createdAt, updatedAt = updatedAt
)

fun WeightRecord.toEntity() = WeightRecordEntity(
    id = id, profileId = profileId, weightKg = weightKg, displayWeight = displayWeight,
    unit = unit.name, recordedAt = recordedAt
)

fun WeightRecordEntity.toDomain() = WeightRecord(
    id = id, profileId = profileId, weightKg = weightKg, displayWeight = displayWeight,
    unit = runCatching { WeightUnit.valueOf(unit) }.getOrDefault(WeightUnit.KG), recordedAt = recordedAt
)

fun WeightRecord.toDto() = WeightRecordDto(
    id = id, profileId = profileId, weightKg = weightKg, displayWeight = displayWeight,
    unit = unit.name, recordedAt = recordedAt
)
