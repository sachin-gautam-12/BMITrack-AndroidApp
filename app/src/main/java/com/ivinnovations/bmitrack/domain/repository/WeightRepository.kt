package com.ivinnovations.bmitrack.domain.repository

import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.model.WeightRecord
import kotlinx.coroutines.flow.Flow

interface WeightRepository {
    fun observeHistory(profileId: String): Flow<List<WeightRecord>>
    fun observeLast7Days(profileId: String): Flow<List<WeightRecord>>
    suspend fun addRecord(accountId: String, record: WeightRecord): Resource<Unit>
}
