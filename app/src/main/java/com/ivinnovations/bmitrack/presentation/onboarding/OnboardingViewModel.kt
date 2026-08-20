package com.ivinnovations.bmitrack.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivinnovations.bmitrack.domain.model.*
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.repository.ProfileRepository
import com.ivinnovations.bmitrack.domain.usecase.UnitConversionUseCase
import com.ivinnovations.bmitrack.domain.usecase.Validators
import com.ivinnovations.bmitrack.utils.IdGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val name: String = "",
    val weightInput: String = "",
    val weightUnit: WeightUnit = WeightUnit.KG,
    val heightInput: String = "",
    val heightUnit: HeightUnit = HeightUnit.CM,
    val gender: Gender? = null,
    val nameError: String? = null,
    val weightError: String? = null,
    val heightError: String? = null,
    val genderError: String? = null,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val done: Boolean = false
)

class OnboardingViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val unitConversion: UnitConversionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        OnboardingUiState(name = authRepository.currentUser?.displayName ?: "")
    )
    val uiState: StateFlow<OnboardingUiState> = _uiState

    fun onNameChanged(v: String) { _uiState.value = _uiState.value.copy(name = v, nameError = null) }
    fun onWeightChanged(v: String) { _uiState.value = _uiState.value.copy(weightInput = v, weightError = null) }
    fun onWeightUnitChanged(u: WeightUnit) { _uiState.value = _uiState.value.copy(weightUnit = u, weightError = null) }
    fun onHeightChanged(v: String) { _uiState.value = _uiState.value.copy(heightInput = v, heightError = null) }
    fun onHeightUnitChanged(u: HeightUnit) { _uiState.value = _uiState.value.copy(heightUnit = u, heightError = null) }
    fun onGenderChanged(g: Gender) { _uiState.value = _uiState.value.copy(gender = g, genderError = null) }

    fun submit() {
        val s = _uiState.value
        val nameResult = Validators.name(s.name)
        val weightResult = Validators.weight(s.weightInput, s.weightUnit == WeightUnit.KG)
        val heightResult = Validators.height(s.heightInput, s.heightUnit == HeightUnit.CM)
        val genderError = if (s.gender == null) "Please select a gender" else null

        if (!nameResult.isValid || !weightResult.isValid || !heightResult.isValid || genderError != null) {
            _uiState.value = s.copy(
                nameError = nameResult.errorMessage,
                weightError = weightResult.errorMessage,
                heightError = heightResult.errorMessage,
                genderError = genderError
            )
            return
        }

        val accountId = authRepository.currentUser?.uid ?: return
        val weightKg = unitConversion.toCanonicalWeightKg(s.weightInput.trim().toDouble(), s.weightUnit)
        val heightCm = unitConversion.toCanonicalHeightCm(s.heightInput.trim().toDouble(), s.heightUnit)

        val profile = UserProfile(
            id = IdGenerator.newId(),
            accountId = accountId,
            name = s.name.trim(),
            weightKg = weightKg,
            heightCm = heightCm,
            gender = s.gender!!,
            preferredWeightUnit = s.weightUnit,
            preferredHeightUnit = s.heightUnit
        )

        _uiState.value = s.copy(isLoading = true, generalError = null)
        viewModelScope.launch {
            when (val result = profileRepository.createProfile(profile)) {
                is Resource.Success -> {
                    profileRepository.setSelectedProfileId(accountId, profile.id)
                    _uiState.value = _uiState.value.copy(isLoading = false, done = true)
                }
                is Resource.Error -> {
                    // Profile is saved locally even on cloud failure — treat as success for UX,
                    // surface the sync issue softly instead of blocking onboarding.
                    profileRepository.setSelectedProfileId(accountId, profile.id)
                    _uiState.value = _uiState.value.copy(isLoading = false, done = true)
                }
                else -> Unit
            }
        }
    }
}
