package com.ivinnovations.bmitrack.domain.repository

import com.ivinnovations.bmitrack.domain.model.AuthUser
import com.ivinnovations.bmitrack.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: AuthUser?
    fun authStateFlow(): Flow<AuthUser?>

    suspend fun signInWithEmail(email: String, password: String): Resource<AuthUser>
    suspend fun registerWithEmail(name: String, email: String, password: String): Resource<AuthUser>
    suspend fun signInWithGoogleIdToken(idToken: String): Resource<AuthUser>
    suspend fun sendPasswordResetEmail(email: String): Resource<Unit>
    fun signOut()
}
