package com.ivinnovations.bmitrack.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Small reusable ViewModelProvider.Factory so every screen can construct its
 * ViewModel with plain constructor injection from AppContainer, without
 * pulling in a DI framework.
 */
class GenericViewModelFactory<VM : ViewModel>(private val creator: () -> VM) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
