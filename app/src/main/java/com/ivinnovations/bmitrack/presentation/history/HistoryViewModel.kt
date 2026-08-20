package com.ivinnovations.bmitrack.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.model.UserProfile
import com.ivinnovations.bmitrack.domain.model.WeightRecord
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.repository.ProfileRepository
import com.ivinnovations.bmitrack.domain.repository.WeightRepository
import com.ivinnovations.bmitrack.domain.usecase.CalculateBmiUseCase
import com.ivinnovations.bmitrack.domain.usecase.UnitConversionUseCase
import com.ivinnovations.bmitrack.domain.usecase.Validators
import com.ivinnovations.bmitrack.utils.IdGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val history: List<WeightRecord> = emptyList(),
    val newWeightInput: String = "",
    val newWeightError: String? = null,
    val isSaving: Boolean = false,
    val generalError: String? = null
)

class HistoryViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val weightRepository: WeightRepository,
    private val calculateBmi: CalculateBmiUseCase,
    private val unitConversion: UnitConversionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState

    init { load() }

    private fun load() {
        val accountId = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            val selectedId = profileRepository.getSelectedProfileId(accountId) ?: return@launch
            profileRepository.observeProfile(selectedId).collectLatest { profile ->
                _uiState.value = _uiState.value.copy(profile = profile)
                if (profile != null) {
                    weightRepository.observeHistory(profile.id).collectLatest { history ->
                        _uiState.value = _uiState.value.copy(isLoading = false, history = history)
                    }
                }
            }
        }
    }

    fun onNewWeightChanged(v: String) {
        _uiState.value = _uiState.value.copy(newWeightInput = v, newWeightError = null)
    }

    fun addWeightEntry() {
        val s = _uiState.value
        val profile = s.profile ?: return
        val isKg = profile.preferredWeightUnit == com.ivinnovations.bmitrack.domain.model.WeightUnit.KG
        val validation = Validators.weight(s.newWeightInput, isKg)
        if (!validation.isValid) {
            _uiState.value = s.copy(newWeightError = validation.errorMessage)
            return
        }

        val accountId = authRepository.currentUser?.uid ?: return
        val enteredValue = s.newWeightInput.trim().toDouble()
        val weightKg = unitConversion.toCanonicalWeightKg(enteredValue, profile.preferredWeightUnit)

        val record = WeightRecord(
            id = IdGenerator.newId(),
            profileId = profile.id,
            weightKg = weightKg,
            displayWeight = enteredValue,
            unit = profile.preferredWeightUnit
        )

        _uiState.value = s.copy(isSaving = true, generalError = null)
        viewModelScope.launch {
            weightRepository.addRecord(accountId, record)
            val updatedProfile = profile.copy(weightKg = weightKg, updatedAt = System.currentTimeMillis())
            when (val result = profileRepository.updateProfile(updatedProfile)) {
                is Resource.Error -> _uiState.value = _uiState.value.copy(isSaving = false, newWeightInput = "", generalError = result.message)
                else -> _uiState.value = _uiState.value.copy(isSaving = false, newWeightInput = "")
            }
        }
    }
}
