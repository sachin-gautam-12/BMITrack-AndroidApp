package com.ivinnovations.bmitrack.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.ivinnovations.bmitrack.data.local.AppDatabase
import com.ivinnovations.bmitrack.data.remote.FirebaseAuthDataSource
import com.ivinnovations.bmitrack.data.remote.FirestoreDataSource
import com.ivinnovations.bmitrack.data.repository.AuthRepositoryImpl
import com.ivinnovations.bmitrack.data.repository.ProfileRepositoryImpl
import com.ivinnovations.bmitrack.data.repository.WeightRepositoryImpl
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.repository.ProfileRepository
import com.ivinnovations.bmitrack.domain.repository.WeightRepository
import com.ivinnovations.bmitrack.domain.usecase.CalculateBmiUseCase
import com.ivinnovations.bmitrack.domain.usecase.UnitConversionUseCase

/**
 * Lightweight manual service locator used instead of a DI framework, so the
 * whole dependency graph is easy to read in one file. Swap for Hilt/Koin if
 * the project grows further.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, AppDatabase.DATABASE_NAME).build()
    }

    private val firebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    private val authDataSource by lazy { FirebaseAuthDataSource(firebaseAuth) }
    private val firestoreDataSource by lazy { FirestoreDataSource(firestore) }

    val authRepository: AuthRepository by lazy { AuthRepositoryImpl(authDataSource) }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(database.userProfileDao(), firestoreDataSource, appContext)
    }

    val weightRepository: WeightRepository by lazy {
        WeightRepositoryImpl(database.weightRecordDao(), database.userProfileDao(), firestoreDataSource)
    }

    val calculateBmiUseCase by lazy { CalculateBmiUseCase() }
    val unitConversionUseCase by lazy { UnitConversionUseCase() }
}
