package com.ivinnovations.bmitrack.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ivinnovations.bmitrack.domain.model.Resource
import com.ivinnovations.bmitrack.domain.model.UserProfile
import com.ivinnovations.bmitrack.domain.repository.AuthRepository
import com.ivinnovations.bmitrack.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class ProfilesUiState(
    val isLoading: Boolean = true,
    val profiles: List<UserProfile> = emptyList(),
    val selectedProfileId: String? = null,
    val profilePendingDelete: UserProfile? = null,
    val errorMessage: String? = null
)

class ProfilesViewModel(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilesUiState())
    val uiState: StateFlow<ProfilesUiState> = _uiState

    private val accountId get() = authRepository.currentUser?.uid

    init { load() }

    private fun load() {
        val id = accountId ?: return
        viewModelScope.launch {
            val selected = profileRepository.getSelectedProfileId(id)
            _uiState.value = _uiState.value.copy(selectedProfileId = selected)
            profileRepository.observeProfiles(id).collectLatest { list ->
                _uiState.value = _uiState.value.copy(isLoading = false, profiles = list)
            }
        }
    }

    fun selectProfile(profileId: String) {
        val id = accountId ?: return
        viewModelScope.launch {
            profileRepository.setSelectedProfileId(id, profileId)
            _uiState.value = _uiState.value.copy(selectedProfileId = profileId)
        }
    }

    fun requestDelete(profile: UserProfile) {
        _uiState.value = _uiState.value.copy(profilePendingDelete = profile)
    }

    fun cancelDelete() {
        _uiState.value = _uiState.value.copy(profilePendingDelete = null)
    }

    fun confirmDelete() {
        val profile = _uiState.value.profilePendingDelete ?: return
        val id = accountId ?: return
        viewModelScope.launch {
            when (val result = profileRepository.deleteProfile(id, profile.id)) {
                is Resource.Error -> _uiState.value = _uiState.value.copy(errorMessage = result.message, profilePendingDelete = null)
                else -> _uiState.value = _uiState.value.copy(profilePendingDelete = null)
            }
            // If the deleted profile was active, promote the next available one so the
            // dashboard never points at a profile that no longer exists.
            if (_uiState.value.selectedProfileId == profile.id) {
                val remaining = _uiState.value.profiles.firstOrNull { it.id != profile.id }
                if (remaining != null) {
                    profileRepository.setSelectedProfileId(id, remaining.id)
                    _uiState.value = _uiState.value.copy(selectedProfileId = remaining.id)
                }
            }
        }
    }
}
