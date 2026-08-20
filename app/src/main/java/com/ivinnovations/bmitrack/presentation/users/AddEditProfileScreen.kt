package com.ivinnovations.bmitrack.presentation.users

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
fun AddEditProfileScreen(profileId: String?, onDone: () -> Unit, onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as BmiTrackApplication).container
    val viewModel: AddEditProfileViewModel = viewModel(
        factory = GenericViewModelFactory {
            AddEditProfileViewModel(container.authRepository, container.profileRepository, container.unitConversionUseCase, profileId)
        }
    )
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.done) { if (state.done) onDone() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditMode) "Edit Profile" else "Add User") },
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
            OutlinedTextField(
                value = state.name, onValueChange = viewModel::onNameChanged,
                label = { Text("Name") }, singleLine = true, isError = state.nameError != null,
                modifier = Modifier.fillMaxWidth()
            )
            InlineFieldError(state.nameError)
            Spacer(Modifier.height(20.dp))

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
            Spacer(Modifier.height(20.dp))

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
            Spacer(Modifier.height(20.dp))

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
            InlineFieldError(state.genderError)

            state.generalError?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(28.dp))
            PrimaryButton(
                text = if (state.isEditMode) "Save Changes" else "Add Profile",
                onClick = viewModel::save,
                isLoading = state.isSaving
            )
        }
    }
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
                    Text(
                        labelOf(option),
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
