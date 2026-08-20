package com.ivinnovations.bmitrack.domain.model

/**
 * Generic wrapper so every ViewModel can expose Loading / Success / Error
 * consistently instead of re-inventing async state handling per screen.
 */
sealed class Resource<out T> {
    object Idle : Resource<Nothing>()
    object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}
