package com.ivinnovations.bmitrack.data.repository

import com.ivinnovations.bmitrack.data.remote.FirebaseAuthDataSource
import com.ivinnovations.bmitrack.domain.model.AuthUser
import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val remote: FirebaseAuthDataSource
) : AuthRepository {

    override val currentUser: AuthUser?
        get() = remote.currentUser

    override fun authStateFlow(): Flow<AuthUser?> = remote.authStateFlow()

    override suspend fun signInWithEmail(email: String, password: String) =
        remote.signIn(email.trim(), password)

    override suspend fun registerWithEmail(name: String, email: String, password: String) =
        remote.register(name.trim(), email.trim(), password)

    override suspend fun signInWithGoogleIdToken(idToken: String) =
        remote.signInWithGoogleIdToken(idToken)

    override suspend fun sendPasswordResetEmail(email: String): Resource<Unit> =
        remote.sendPasswordReset(email.trim())

    override fun signOut() = remote.signOut()
}
