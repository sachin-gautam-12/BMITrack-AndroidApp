package com.ivinnovations.bmitrack.domain.repository

import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observeProfiles(accountId: String): Flow<List<UserProfile>>
    fun observeProfile(profileId: String): Flow<UserProfile?>

    suspend fun createProfile(profile: UserProfile): Resource<UserProfile>
    suspend fun updateProfile(profile: UserProfile): Resource<UserProfile>
    suspend fun deleteProfile(accountId: String, profileId: String): Resource<Unit>

    suspend fun getSelectedProfileId(accountId: String): String?
    suspend fun setSelectedProfileId(accountId: String, profileId: String)

    /** Pulls latest data from Firestore into the local Room cache (offline support). */
    suspend fun syncFromCloud(accountId: String): Resource<Unit>
}
