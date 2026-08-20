package com.ivinnovations.bmitrack.data.local.dao

import androidx.room.*
import com.ivinnovations.bmitrack.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE accountId = :accountId ORDER BY createdAt ASC")
    fun observeProfiles(accountId: String): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE id = :profileId LIMIT 1")
    fun observeProfile(profileId: String): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(profiles: List<UserProfileEntity>)

    @Query("DELETE FROM user_profiles WHERE id = :profileId")
    suspend fun delete(profileId: String)
}
