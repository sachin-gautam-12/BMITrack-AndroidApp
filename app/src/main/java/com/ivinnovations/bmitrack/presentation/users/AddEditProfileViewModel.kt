package com.ivinnovations.bmitrack.presentation.users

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AddEditProfileUiState(
    val isEditMode: Boolean = false,
    val existingProfileId: String? = null,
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
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val generalError: String? = null,
    val done: Boolean = false
)

class AddEditProfileViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val unitConversion: UnitConversionUseCase,
    private val profileId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditProfileUiState(isEditMode = profileId != null))
    val uiState: StateFlow<AddEditProfileUiState> = _uiState

    init {
        if (profileId != null) loadExisting(profileId) else _uiState.value = _uiState.value.copy(isLoading = false)
    }

    private fun loadExisting(id: String) {
        viewModelScope.launch {
            val profile = profileRepository.observeProfile(id).first()
            if (profile != null) {
                val displayWeight = unitConversion.fromCanonicalWeightKg(profile.weightKg, profile.preferredWeightUnit)
                val displayHeight = unitConversion.fromCanonicalHeightCm(profile.heightCm, profile.preferredHeightUnit)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    existingProfileId = profile.id,
                    name = profile.name,
                    weightInput = String.format("%.1f", displayWeight),
                    weightUnit = profile.preferredWeightUnit,
                    heightInput = String.format("%.1f", displayHeight),
                    heightUnit = profile.preferredHeightUnit,
                    gender = profile.gender
                )
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false, generalError = "Profile not found")
            }
        }
    }

    fun onNameChanged(v: String) { _uiState.value = _uiState.value.copy(name = v, nameError = null) }
    fun onWeightChanged(v: String) { _uiState.value = _uiState.value.copy(weightInput = v, weightError = null) }
    fun onWeightUnitChanged(u: WeightUnit) { _uiState.value = _uiState.value.copy(weightUnit = u) }
    fun onHeightChanged(v: String) { _uiState.value = _uiState.value.copy(heightInput = v, heightError = null) }
    fun onHeightUnitChanged(u: HeightUnit) { _uiState.value = _uiState.value.copy(heightUnit = u) }
    fun onGenderChanged(g: Gender) { _uiState.value = _uiState.value.copy(gender = g, genderError = null) }

    fun save() {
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
            id = s.existingProfileId ?: IdGenerator.newId(),
            accountId = accountId,
            name = s.name.trim(),
            weightKg = weightKg,
            heightCm = heightCm,
            gender = s.gender!!,
            preferredWeightUnit = s.weightUnit,
            preferredHeightUnit = s.heightUnit,
            updatedAt = System.currentTimeMillis()
        )

        _uiState.value = s.copy(isSaving = true, generalError = null)
        viewModelScope.launch {
            val result = if (s.isEditMode) profileRepository.updateProfile(profile) else profileRepository.createProfile(profile)
            when (result) {
                is Resource.Error -> _uiState.value = _uiState.value.copy(isSaving = false, generalError = result.message, done = true)
                else -> {
                    if (!s.isEditMode) profileRepository.setSelectedProfileId(accountId, profile.id)
                    _uiState.value = _uiState.value.copy(isSaving = false, done = true)
                }
            }
        }
    }
}
