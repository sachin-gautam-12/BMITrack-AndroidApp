package com.ivinnovations.bmitrack.domain.model

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?
)
