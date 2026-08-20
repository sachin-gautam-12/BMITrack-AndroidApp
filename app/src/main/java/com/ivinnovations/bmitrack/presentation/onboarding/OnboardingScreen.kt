package com.ivinnovations.bmitrack.presentation.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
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
import com.ivinnovations.bmitrack.presentation.components.InlineFieldError
import com.ivinnovations.bmitrack.presentation.components.PrimaryButton
import com.ivinnovations.bmitrack.utils.GenericViewModelFactory

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as BmiTrackApplication).container
    val viewModel: OnboardingViewModel = viewModel(
        factory = GenericViewModelFactory {
            OnboardingViewModel(container.authRepository, container.profileRepository, container.unitConversionUseCase)
        }
    )
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.done) { if (state.done) onDone() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Text("Tell us about you", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "This helps us calculate your BMI accurately.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChanged,
            label = { Text("Your Name") },
            singleLine = true,
            isError = state.nameError != null,
            modifier = Modifier.fillMaxWidth()
        )
        InlineFieldError(state.nameError)
        Spacer(Modifier.height(20.dp))

        Text("Weight", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row {
            OutlinedTextField(
                value = state.weightInput,
                onValueChange = viewModel::onWeightChanged,
                placeholder = { Text("e.g. 70.5") },
                isError = state.weightError != null,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            UnitToggle(
                options = WeightUnit.values().toList(),
                selected = state.weightUnit,
                labelOf = { it.label },
                onSelected = viewModel::onWeightUnitChanged
            )
        }
        InlineFieldError(state.weightError)
        Spacer(Modifier.height(20.dp))

        Text("Height", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row {
            OutlinedTextField(
                value = state.heightInput,
                onValueChange = viewModel::onHeightChanged,
                placeholder = { Text("e.g. 175") },
                isError = state.heightError != null,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            UnitToggle(
                options = HeightUnit.values().toList(),
                selected = state.heightUnit,
                labelOf = { it.label },
                onSelected = viewModel::onHeightUnitChanged
            )
        }
        InlineFieldError(state.heightError)
        Spacer(Modifier.height(20.dp))

        Text("Gender", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Gender.values().forEach { gender ->
                GenderChip(
                    label = gender.label,
                    selected = state.gender == gender,
                    onClick = { viewModel.onGenderChanged(gender) }
                )
            }
        }
        InlineFieldError(state.genderError)

        state.generalError?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(32.dp))
        PrimaryButton(text = "Continue", onClick = viewModel::submit, isLoading = state.isLoading)
    }
}

@Composable
private fun <T> UnitToggle(options: List<T>, selected: T, labelOf: (T) -> String, onSelected: (T) -> Unit) {
    Row(
        modifier = Modifier
            .height(56.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
            .then(Modifier)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .selectable(selected = isSelected, onClick = { onSelected(option) })
                    .fillMaxHeight()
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

@Composable
private fun GenderChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
        modifier = Modifier.selectable(selected = selected, onClick = onClick)
    ) {
        Text(
            label,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
