package com.ivinnovations.bmitrack.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.usecase.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val success: Boolean = false
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    fun onNameChanged(v: String) { _uiState.value = _uiState.value.copy(name = v, nameError = null) }
    fun onEmailChanged(v: String) { _uiState.value = _uiState.value.copy(email = v, emailError = null) }
    fun onPasswordChanged(v: String) { _uiState.value = _uiState.value.copy(password = v, passwordError = null) }
    fun onConfirmPasswordChanged(v: String) { _uiState.value = _uiState.value.copy(confirmPassword = v, confirmPasswordError = null) }

    fun register() {
        val s = _uiState.value
        val nameResult = Validators.name(s.name)
        val emailResult = Validators.email(s.email)
        val passwordResult = Validators.password(s.password)
        val confirmResult = Validators.confirmPassword(s.password, s.confirmPassword)

        if (!nameResult.isValid || !emailResult.isValid || !passwordResult.isValid || !confirmResult.isValid) {
            _uiState.value = s.copy(
                nameError = nameResult.errorMessage,
                emailError = emailResult.errorMessage,
                passwordError = passwordResult.errorMessage,
                confirmPasswordError = confirmResult.errorMessage
            )
            return
        }

        _uiState.value = s.copy(isLoading = true, generalError = null)
        viewModelScope.launch {
            when (val result = authRepository.registerWithEmail(s.name, s.email, s.password)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(isLoading = false, success = true)
                is Resource.Error -> _uiState.value = _uiState.value.copy(isLoading = false, generalError = result.message)
                else -> Unit
            }
        }
    }
}
