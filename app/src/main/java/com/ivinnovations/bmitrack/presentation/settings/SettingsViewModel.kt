package com.ivinnovations.bmitrack.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivinnovations.bmitrack.domain.model.*
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.repository.ProfileRepository
import com.ivinnovations.bmitrack.domain.repository.WeightRepository
import com.ivinnovations.bmitrack.domain.usecase.UnitConversionUseCase
import com.ivinnovations.bmitrack.domain.usecase.Validators
import com.ivinnovations.bmitrack.utils.IdGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isLoading: Boolean = true,
    val accountEmail: String = "",
    val name: String = "",
    val weightInput: String = "",
    val weightUnit: WeightUnit = WeightUnit.KG,
    val heightInput: String = "",
    val heightUnit: HeightUnit = HeightUnit.CM,
    val gender: Gender = Gender.OTHER,
    val nameError: String? = null,
    val weightError: String? = null,
    val heightError: String? = null,
    val isSaving: Boolean = false,
    val saveSuccessMessage: String? = null,
    val generalError: String? = null,
    val loggedOut: Boolean = false
)

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val weightRepository: WeightRepository,
    private val unitConversion: UnitConversionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState
    private var activeProfileId: String? = null

    init { load() }

    private fun load() {
        val accountId = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            val selectedId = profileRepository.getSelectedProfileId(accountId) ?: return@launch
            val profile = profileRepository.observeProfile(selectedId).first() ?: return@launch
            activeProfileId = profile.id
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                accountEmail = authRepository.currentUser?.email ?: "",
                name = profile.name,
                weightInput = String.format("%.1f", unitConversion.fromCanonicalWeightKg(profile.weightKg, profile.preferredWeightUnit)),
                weightUnit = profile.preferredWeightUnit,
                heightInput = String.format("%.1f", unitConversion.fromCanonicalHeightCm(profile.heightCm, profile.preferredHeightUnit)),
                heightUnit = profile.preferredHeightUnit,
                gender = profile.gender
            )
        }
    }

    fun onNameChanged(v: String) { _uiState.value = _uiState.value.copy(name = v, nameError = null) }
    fun onWeightChanged(v: String) { _uiState.value = _uiState.value.copy(weightInput = v, weightError = null) }
    fun onHeightChanged(v: String) { _uiState.value = _uiState.value.copy(heightInput = v, heightError = null) }
    fun onGenderChanged(g: Gender) { _uiState.value = _uiState.value.copy(gender = g) }

    fun onWeightUnitChanged(u: WeightUnit) {
        val s = _uiState.value
        val currentKg = runCatching { unitConversion.toCanonicalWeightKg(s.weightInput.trim().toDouble(), s.weightUnit) }.getOrNull()
        val converted = currentKg?.let { unitConversion.fromCanonicalWeightKg(it, u) }
        _uiState.value = s.copy(weightUnit = u, weightInput = converted?.let { String.format("%.1f", it) } ?: s.weightInput)
    }

    fun onHeightUnitChanged(u: HeightUnit) {
        val s = _uiState.value
        val currentCm = runCatching { unitConversion.toCanonicalHeightCm(s.heightInput.trim().toDouble(), s.heightUnit) }.getOrNull()
        val converted = currentCm?.let { unitConversion.fromCanonicalHeightCm(it, u) }
        _uiState.value = s.copy(heightUnit = u, heightInput = converted?.let { String.format("%.1f", it) } ?: s.heightInput)
    }

    fun save() {
        val s = _uiState.value
        val profileId = activeProfileId ?: return
        val accountId = authRepository.currentUser?.uid ?: return

        val nameResult = Validators.name(s.name)
        val weightResult = Validators.weight(s.weightInput, s.weightUnit == WeightUnit.KG)
        val heightResult = Validators.height(s.heightInput, s.heightUnit == HeightUnit.CM)

        if (!nameResult.isValid || !weightResult.isValid || !heightResult.isValid) {
            _uiState.value = s.copy(nameError = nameResult.errorMessage, weightError = weightResult.errorMessage, heightError = heightResult.errorMessage)
            return
        }

        _uiState.value = s.copy(isSaving = true, generalError = null, saveSuccessMessage = null)
        viewModelScope.launch {
            val existing = profileRepository.observeProfile(profileId).first() ?: return@launch
            val newWeightKg = unitConversion.toCanonicalWeightKg(s.weightInput.trim().toDouble(), s.weightUnit)
            val newHeightCm = unitConversion.toCanonicalHeightCm(s.heightInput.trim().toDouble(), s.heightUnit)
            val weightChanged = kotlin.math.abs(newWeightKg - existing.weightKg) > 0.001

            val updated = existing.copy(
                name = s.name.trim(),
                weightKg = newWeightKg,
                heightCm = newHeightCm,
                gender = s.gender,
                preferredWeightUnit = s.weightUnit,
                preferredHeightUnit = s.heightUnit,
                updatedAt = System.currentTimeMillis()
            )

            when (val result = profileRepository.updateProfile(updated)) {
                is Resource.Error -> _uiState.value = _uiState.value.copy(isSaving = false, generalError = result.message)
                else -> {
                    // Weight changes create a new history entry (never overwrite past records).
                    if (weightChanged) {
                        weightRepository.addRecord(
                            accountId,
                            WeightRecord(
                                id = IdGenerator.newId(),
                                profileId = updated.id,
                                weightKg = newWeightKg,
                                displayWeight = s.weightInput.trim().toDouble(),
                                unit = s.weightUnit
                            )
                        )
                    }
                    _uiState.value = _uiState.value.copy(isSaving = false, saveSuccessMessage = "Changes saved")
                }
            }
        }
    }

    fun logout() {
        authRepository.signOut()
        _uiState.value = _uiState.value.copy(loggedOut = true)
    }
}
