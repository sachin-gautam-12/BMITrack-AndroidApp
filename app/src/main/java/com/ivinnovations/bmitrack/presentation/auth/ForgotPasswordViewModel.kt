package com.ivinnovations.bmitrack.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.usecase.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val generalError: String? = null
)

class ForgotPasswordViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState

    fun onEmailChanged(v: String) {
        _uiState.value = _uiState.value.copy(email = v, emailError = null, generalError = null, successMessage = null)
    }

    fun sendResetEmail() {
        val result = Validators.email(_uiState.value.email)
        if (!result.isValid) {
            _uiState.value = _uiState.value.copy(emailError = result.errorMessage)
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true, generalError = null)
        viewModelScope.launch {
            when (val res = authRepository.sendPasswordResetEmail(_uiState.value.email)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    successMessage = "Password reset email sent successfully."
                )
                is Resource.Error -> _uiState.value = _uiState.value.copy(isLoading = false, generalError = res.message)
                else -> Unit
            }
        }
    }
}
