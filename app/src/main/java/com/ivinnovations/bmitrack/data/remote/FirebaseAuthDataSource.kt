package com.ivinnovations.bmitrack.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.ivinnovations.bmitrack.domain.model.AuthUser
import com.ivinnovations.bmitrack.domain.model.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Thin wrapper around FirebaseAuth. Translates raw Firebase exceptions into
 * friendly, user-safe messages — raw exception text is never shown to users.
 */
class FirebaseAuthDataSource(private val auth: FirebaseAuth) {

    val currentUser: AuthUser?
        get() = auth.currentUser?.let { AuthUser(it.uid, it.email, it.displayName) }

    fun authStateFlow(): Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.let { AuthUser(it.uid, it.email, it.displayName) })
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(email: String, password: String): Resource<AuthUser> = safeCall {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val u = result.user ?: throw IllegalStateException("No user returned")
        AuthUser(u.uid, u.email, u.displayName)
    }

    suspend fun register(name: String, email: String, password: String): Resource<AuthUser> = safeCall {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val u = result.user ?: throw IllegalStateException("No user returned")
        val profileUpdate = com.google.firebase.auth.UserProfileChangeRequest.Builder()
            .setDisplayName(name)
            .build()
        u.updateProfile(profileUpdate).await()
        AuthUser(u.uid, u.email, name)
    }

    suspend fun signInWithGoogleIdToken(idToken: String): Resource<AuthUser> = safeCall {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val u = result.user ?: throw IllegalStateException("No user returned")
        AuthUser(u.uid, u.email, u.displayName)
    }

    suspend fun sendPasswordReset(email: String): Resource<Unit> = safeCall {
        auth.sendPasswordResetEmail(email).await()
    }

    fun signOut() = auth.signOut()

    private inline fun <T> safeCall(block: () -> T): Resource<T> {
        return try {
            Resource.Success(block())
        } catch (e: Exception) {
            Resource.Error(mapAuthError(e))
        }
    }

    private fun mapAuthError(e: Exception): String {
        val message = e.message ?: ""
        return when {
            message.contains("badly formatted", ignoreCase = true) -> "That email address looks invalid."
            message.contains("no user record", ignoreCase = true) -> "No account found with that email."
            message.contains("password is invalid", ignoreCase = true) -> "Incorrect password. Please try again."
            message.contains("email address is already in use", ignoreCase = true) -> "An account already exists with this email."
            message.contains("network error", ignoreCase = true) -> "Network error. Please check your connection."
            message.contains("too many requests", ignoreCase = true) -> "Too many attempts. Please try again later."
            message.contains("weak password", ignoreCase = true) -> "Please choose a stronger password."
            else -> "Something went wrong. Please try again."
        }
    }
}
