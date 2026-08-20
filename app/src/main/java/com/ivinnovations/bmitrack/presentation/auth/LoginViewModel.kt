package com.ivinnovations.bmitrack.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.repository.ProfileRepository
import com.ivinnovations.bmitrack.domain.usecase.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val loginSuccess: Boolean = false,
    val hasProfiles: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onEmailChanged(value: String) {
        _uiState.value = _uiState.value.copy(email = value, emailError = null, generalError = null)
    }

    fun onPasswordChanged(value: String) {
        _uiState.value = _uiState.value.copy(password = value, passwordError = null, generalError = null)
    }

    fun login() {
        val state = _uiState.value
        val emailResult = Validators.email(state.email)
        val passwordResult = if (state.password.isEmpty()) {
            com.ivinnovations.bmitrack.domain.usecase.ValidationResult(false, "Password cannot be empty")
        } else com.ivinnovations.bmitrack.domain.usecase.ValidationResult(true)

        if (!emailResult.isValid || !passwordResult.isValid) {
            _uiState.value = state.copy(emailError = emailResult.errorMessage, passwordError = passwordResult.errorMessage)
            return
        }

        _uiState.value = state.copy(isLoading = true, generalError = null)
        viewModelScope.launch {
            when (val result = authRepository.signInWithEmail(state.email, state.password)) {
                is Resource.Success -> checkProfilesAndFinish(result.data.uid)
                is Resource.Error -> _uiState.value = _uiState.value.copy(isLoading = false, generalError = result.message)
                else -> Unit
            }
        }
    }

    fun loginWithGoogle(idToken: String) {
        _uiState.value = _uiState.value.copy(isLoading = true, generalError = null)
        viewModelScope.launch {
            when (val result = authRepository.signInWithGoogleIdToken(idToken)) {
                is Resource.Success -> checkProfilesAndFinish(result.data.uid)
                is Resource.Error -> _uiState.value = _uiState.value.copy(isLoading = false, generalError = result.message)
                else -> Unit
            }
        }
    }

    private suspend fun checkProfilesAndFinish(accountId: String) {
        profileRepository.syncFromCloud(accountId)
        val profiles = profileRepository.observeProfiles(accountId).first()
        _uiState.value = _uiState.value.copy(isLoading = false, loginSuccess = true, hasProfiles = profiles.isNotEmpty())
    }
}
