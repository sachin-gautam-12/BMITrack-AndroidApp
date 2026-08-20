package com.ivinnovations.bmitrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ivinnovations.bmitrack.data.local.entity.WeightRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightRecordDao {
    @Query("SELECT * FROM weight_records WHERE profileId = :profileId ORDER BY recordedAt DESC")
    fun observeHistory(profileId: String): Flow<List<WeightRecordEntity>>

    @Query("SELECT * FROM weight_records WHERE profileId = :profileId AND recordedAt >= :sinceMillis ORDER BY recordedAt ASC")
    fun observeSince(profileId: String, sinceMillis: Long): Flow<List<WeightRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: WeightRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<WeightRecordEntity>)
}
