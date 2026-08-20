package com.ivinnovations.bmitrack.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import com.ivinnovations.bmitrack.data.remote.dto.ProfileDto
import com.ivinnovations.bmitrack.data.remote.dto.WeightRecordDto
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Firestore structure:
 * users/{accountId}/profiles/{profileId}
 * users/{accountId}/profiles/{profileId}/weightHistory/{recordId}
 */
class FirestoreDataSource(private val firestore: FirebaseFirestore) {

    private fun profilesCollection(accountId: String) =
        firestore.collection("users").document(accountId).collection("profiles")

    private fun historyCollection(accountId: String, profileId: String) =
        profilesCollection(accountId).document(profileId).collection("weightHistory")

    suspend fun getProfiles(accountId: String): List<ProfileDto> {
        val snapshot = profilesCollection(accountId).get().await()
        return snapshot.documents.mapNotNull { it.toObject(ProfileDto::class.java) }
    }

    fun observeProfiles(accountId: String): Flow<List<ProfileDto>> = callbackFlow {
        val registration = profilesCollection(accountId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val profiles = snapshot?.documents?.mapNotNull { it.toObject(ProfileDto::class.java) } ?: emptyList()
            trySend(profiles)
        }
        awaitClose { registration.remove() }
    }

    suspend fun upsertProfile(accountId: String, profile: ProfileDto) {
        profilesCollection(accountId).document(profile.id).set(profile).await()
    }

    suspend fun deleteProfile(accountId: String, profileId: String) {
        profilesCollection(accountId).document(profileId).delete().await()
    }

    suspend fun addWeightRecord(accountId: String, record: WeightRecordDto) {
        historyCollection(accountId, record.profileId).document(record.id).set(record).await()
    }

    suspend fun getHistory(accountId: String, profileId: String): List<WeightRecordDto> {
        val snapshot = historyCollection(accountId, profileId).get().await()
        return snapshot.documents.mapNotNull { it.toObject(WeightRecordDto::class.java) }
    }
}
