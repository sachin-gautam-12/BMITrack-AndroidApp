package com.ivinnovations.bmitrack.presentation.users

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ivinnovations.bmitrack.BmiTrackApplication
import com.ivinnovations.bmitrack.presentation.components.EmptyState
import com.ivinnovations.bmitrack.presentation.components.FullScreenLoading
import com.ivinnovations.bmitrack.presentation.components.ProfileCard
import com.ivinnovations.bmitrack.utils.GenericViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilesScreen(
    onNavigateBack: () -> Unit,
    onAddProfile: () -> Unit,
    onEditProfile: (String) -> Unit,
    onProfileSelected: () -> Unit
) {
    val context = LocalContext.current
    val container = (context.applicationContext as BmiTrackApplication).container
    val viewModel: ProfilesViewModel = viewModel(
        factory = GenericViewModelFactory { ProfilesViewModel(container.authRepository, container.profileRepository) }
    )
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profiles") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") } }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProfile) { Icon(Icons.Filled.PersonAdd, contentDescription = "Add User") }
        }
    ) { padding ->
        when {
            state.isLoading -> FullScreenLoading(modifier = Modifier.padding(padding))
            state.profiles.isEmpty() -> EmptyState(
                title = "Create your first profile to start tracking BMI.",
                message = "Add a profile to begin.",
                actionLabel = "Add Profile",
                onAction = onAddProfile,
                modifier = Modifier.padding(padding).fillMaxSize().wrapContentSize(androidx.compose.ui.Alignment.Center)
            )
            else -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.profiles, key = { it.id }) { profile ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        ProfileCard(
                            profile = profile,
                            isSelected = profile.id == state.selectedProfileId,
                            onClick = { viewModel.selectProfile(profile.id); onProfileSelected() },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = { onEditProfile(profile.id) }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit ${profile.name}")
                        }
                        IconButton(onClick = { viewModel.requestDelete(profile) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete ${profile.name}")
                        }
                    }
                }
            }
        }

        state.profilePendingDelete?.let { profile ->
            AlertDialog(
                onDismissRequest = viewModel::cancelDelete,
                title = { Text("Delete profile?") },
                text = { Text("This will permanently delete ${profile.name}'s data, including weight history. This cannot be undone.") },
                confirmButton = {
                    TextButton(onClick = viewModel::confirmDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = { TextButton(onClick = viewModel::cancelDelete) { Text("Cancel") } }
            )
        }
    }
}
