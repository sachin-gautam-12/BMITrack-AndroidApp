package com.ivinnovations.bmitrack.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ivinnovations.bmitrack.BmiTrackApplication
import com.ivinnovations.bmitrack.domain.model.Gender
import com.ivinnovations.bmitrack.domain.model.HeightUnit
import com.ivinnovations.bmitrack.domain.model.WeightUnit
import com.ivinnovations.bmitrack.presentation.components.FullScreenLoading
import com.ivinnovations.bmitrack.presentation.components.InlineFieldError
import com.ivinnovations.bmitrack.presentation.components.PrimaryButton
import com.ivinnovations.bmitrack.utils.GenericViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onNavigateBack: () -> Unit, onLoggedOut: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as BmiTrackApplication).container
    val viewModel: SettingsViewModel = viewModel(
        factory = GenericViewModelFactory {
            SettingsViewModel(container.authRepository, container.profileRepository, container.weightRepository, container.unitConversionUseCase)
        }
    )
    val state by viewModel.uiState.collectAsState()
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(state.loggedOut) { if (state.loggedOut) onLoggedOut() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            FullScreenLoading(modifier = Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            SectionLabel("Account")
            OutlinedTextField(value = state.accountEmail, onValueChange = {}, readOnly = true, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(20.dp))

            SectionLabel("Profile")
            OutlinedTextField(
                value = state.name, onValueChange = viewModel::onNameChanged,
                label = { Text("Name") }, isError = state.nameError != null, modifier = Modifier.fillMaxWidth()
            )
            InlineFieldError(state.nameError)
            Spacer(Modifier.height(14.dp))

            Text("Weight", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row {
                OutlinedTextField(
                    value = state.weightInput, onValueChange = viewModel::onWeightChanged,
                    isError = state.weightError != null, modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                SegmentedToggle(WeightUnit.values().toList(), state.weightUnit, { it.label }, viewModel::onWeightUnitChanged)
            }
            InlineFieldError(state.weightError)
            Spacer(Modifier.height(14.dp))

            Text("Height", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row {
                OutlinedTextField(
                    value = state.heightInput, onValueChange = viewModel::onHeightChanged,
                    isError = state.heightError != null, modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                SegmentedToggle(HeightUnit.values().toList(), state.heightUnit, { it.label }, viewModel::onHeightUnitChanged)
            }
            InlineFieldError(state.heightError)
            Spacer(Modifier.height(14.dp))

            Text("Gender", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Gender.values().forEach { gender ->
                    Surface(
                        color = if (state.gender == gender) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.selectable(selected = state.gender == gender, onClick = { viewModel.onGenderChanged(gender) })
                    ) {
                        Text(
                            gender.label,
                            color = if (state.gender == gender) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            state.saveSuccessMessage?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }
            state.generalError?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(18.dp))
            PrimaryButton(text = "Save Changes", onClick = viewModel::save, isLoading = state.isSaving)

            Spacer(Modifier.height(28.dp))
            SectionLabel("About")
            Text("App Version 1.0.0", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(Modifier.height(28.dp))
            OutlinedButton(
                onClick = { showLogoutConfirm = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Logout")
            }
            Spacer(Modifier.height(24.dp))
        }

        if (showLogoutConfirm) {
            AlertDialog(
                onDismissRequest = { showLogoutConfirm = false },
                title = { Text("Log out?") },
                text = { Text("You'll need to sign in again to access your profiles.") },
                confirmButton = {
                    TextButton(onClick = { showLogoutConfirm = false; viewModel.logout() }) {
                        Text("Logout", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = { TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel") } }
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun <T> SegmentedToggle(options: List<T>, selected: T, labelOf: (T) -> String, onSelected: (T) -> Unit) {
    Row(modifier = Modifier.height(56.dp).clip(RoundedCornerShape(10.dp))) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.selectable(selected = isSelected, onClick = { onSelected(option) }).fillMaxHeight()
            ) {
                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text(labelOf(option), color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
