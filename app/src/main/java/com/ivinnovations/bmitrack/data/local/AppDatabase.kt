package com.ivinnovations.bmitrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ivinnovations.bmitrack.data.local.dao.UserProfileDao
import com.ivinnovations.bmitrack.data.local.dao.WeightRecordDao
import com.ivinnovations.bmitrack.data.local.entity.UserProfileEntity
import com.ivinnovations.bmitrack.data.local.entity.WeightRecordEntity

@Database(
    entities = [UserProfileEntity::class, WeightRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun weightRecordDao(): WeightRecordDao

    companion object {
        const val DATABASE_NAME = "bmitrack.db"
    }
}
