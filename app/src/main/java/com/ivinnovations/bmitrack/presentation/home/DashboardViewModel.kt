package com.ivinnovations.bmitrack.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivinnovations.bmitrack.domain.model.UserProfile
import com.ivinnovations.bmitrack.domain.model.WeightRecord
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.repository.ProfileRepository
import com.ivinnovations.bmitrack.domain.repository.WeightRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = true,
    val greetingName: String = "",
    val activeProfile: UserProfile? = null,
    val recentHistory: List<WeightRecord> = emptyList(),
    val errorMessage: String? = null
)

class DashboardViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository,
    private val weightRepository: WeightRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState

    init { load() }

    fun load() {
        val accountId = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            profileRepository.syncFromCloud(accountId)
            val selectedId = profileRepository.getSelectedProfileId(accountId)

            val profilesFlow = profileRepository.observeProfiles(accountId)
            profilesFlow.collectLatest { profiles ->
                if (profiles.isEmpty()) {
                    _uiState.value = _uiState.value.copy(isLoading = false, activeProfile = null)
                    return@collectLatest
                }
                val active = profiles.firstOrNull { it.id == selectedId } ?: profiles.first()
                if (active.id != selectedId) {
                    profileRepository.setSelectedProfileId(accountId, active.id)
                }

                weightRepository.observeLast7Days(active.id).collectLatest { history ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        activeProfile = active,
                        recentHistory = history,
                        errorMessage = null
                    )
                }
            }
        }
    }
}
