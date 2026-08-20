package com.ivinnovations.bmitrack.data.repository

import com.ivinnovations.bmitrack.data.local.dao.UserProfileDao
import com.ivinnovations.bmitrack.data.local.dao.WeightRecordDao
import com.ivinnovations.bmitrack.data.remote.FirestoreDataSource
import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.model.WeightRecord
import com.ivinnovations.bmitrack.domain.repository.WeightRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class WeightRepositoryImpl(
    private val weightDao: WeightRecordDao,
    private val profileDao: UserProfileDao,
    private val remote: FirestoreDataSource
) : WeightRepository {

    override fun observeHistory(profileId: String): Flow<List<WeightRecord>> =
        weightDao.observeHistory(profileId).map { list -> list.map { it.toDomain() } }

    override fun observeLast7Days(profileId: String): Flow<List<WeightRecord>> {
        val sevenDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
        return weightDao.observeSince(profileId, sevenDaysAgo).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun addRecord(accountId: String, record: WeightRecord): Resource<Unit> = try {
        // Persist the historical record (never overwritten). The caller (ViewModel)
        // is responsible for also updating the profile's current weight via
        // ProfileRepository.updateProfile, so BMI/dashboard reflect it immediately.
        weightDao.insert(record.toEntity())
        remote.addWeightRecord(accountId, record.toDto())
        Resource.Success(Unit)
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Could not sync weight entry to the cloud. Saved locally.")
    }
}
