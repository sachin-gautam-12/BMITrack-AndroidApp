package com.ivinnovations.bmitrack.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ivinnovations.bmitrack.data.local.dao.UserProfileDao
import com.ivinnovations.bmitrack.data.remote.FirestoreDataSource
import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.model.UserProfile
import com.ivinnovations.bmitrack.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bmitrack_prefs")

/**
 * Room is the source of truth the UI reads from (so the app never blocks on
 * network / shows blank screens offline). Firestore is written through and
 * used to hydrate Room on sign-in / reconnect.
 */
class ProfileRepositoryImpl(
    private val dao: UserProfileDao,
    private val remote: FirestoreDataSource,
    private val context: Context
) : ProfileRepository {

    override fun observeProfiles(accountId: String): Flow<List<UserProfile>> =
        dao.observeProfiles(accountId).map { list -> list.map { it.toDomain() } }

    override fun observeProfile(profileId: String): Flow<UserProfile?> =
        dao.observeProfile(profileId).map { it?.toDomain() }

    override suspend fun createProfile(profile: UserProfile): Resource<UserProfile> = try {
        dao.upsert(profile.toEntity())
        remote.upsertProfile(profile.accountId, profile.toDto())
        Resource.Success(profile)
    } catch (e: Exception) {
        // Still saved locally even if cloud write fails — offline-friendly.
        Resource.Error(e.message ?: "Could not sync profile to the cloud. Saved locally.")
    }

    override suspend fun updateProfile(profile: UserProfile): Resource<UserProfile> = try {
        dao.upsert(profile.toEntity())
        remote.upsertProfile(profile.accountId, profile.toDto())
        Resource.Success(profile)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Could not sync changes to the cloud. Saved locally.")
    }

    override suspend fun deleteProfile(accountId: String, profileId: String): Resource<Unit> = try {
        dao.delete(profileId)
        remote.deleteProfile(accountId, profileId)
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Could not delete profile from the cloud.")
    }

    override suspend fun getSelectedProfileId(accountId: String): String? {
        val key = stringPreferencesKey("selected_profile_$accountId")
        return context.dataStore.data.first()[key]
    }

    override suspend fun setSelectedProfileId(accountId: String, profileId: String) {
        val key = stringPreferencesKey("selected_profile_$accountId")
        context.dataStore.edit { it[key] = profileId }
    }

    override suspend fun syncFromCloud(accountId: String): Resource<Unit> = try {
        val cloudProfiles = remote.getProfiles(accountId)
        dao.upsertAll(cloudProfiles.map { it.toEntity() })
        Resource.Success(Unit)
    } catch (e: Exception) {
        // Non-fatal: local cache remains usable while offline.
        Resource.Error(e.message ?: "Could not reach the server. Showing saved data.")
    }
}
