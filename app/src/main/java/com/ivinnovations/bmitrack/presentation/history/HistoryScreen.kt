package com.ivinnovations.bmitrack.presentation.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ivinnovations.bmitrack.BmiTrackApplication
import com.ivinnovations.bmitrack.presentation.components.EmptyState
import com.ivinnovations.bmitrack.presentation.components.FullScreenLoading
import com.ivinnovations.bmitrack.presentation.components.InlineFieldError
import com.ivinnovations.bmitrack.presentation.components.PrimaryButton
import com.ivinnovations.bmitrack.utils.DateFormatter
import com.ivinnovations.bmitrack.utils.GenericViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val container = (context.applicationContext as BmiTrackApplication).container
    val viewModel: HistoryViewModel = viewModel(
        factory = GenericViewModelFactory {
            HistoryViewModel(
                container.authRepository, container.profileRepository, container.weightRepository,
                container.calculateBmiUseCase, container.unitConversionUseCase
            )
        }
    )
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weight History") },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(8.dp))
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Log a new weight entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = state.newWeightInput,
                            onValueChange = viewModel::onNewWeightChanged,
                            placeholder = { Text(state.profile?.preferredWeightUnit?.label ?: "") },
                            isError = state.newWeightError != null,
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(Modifier.width(10.dp))
                        Button(onClick = viewModel::addWeightEntry, enabled = !state.isSaving) {
                            Text(if (state.isSaving) "Saving..." else "Add")
                        }
                    }
                    InlineFieldError(state.newWeightError)
                    state.generalError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            if (state.isLoading) {
                FullScreenLoading()
            } else if (state.history.isEmpty()) {
                EmptyState(
                    title = "No weight history yet.",
                    message = "Update your weight to start tracking your progress.",
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text("All Entries", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.history) { record ->
                        Card(shape = RoundedCornerShape(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(DateFormatter.fullDate(record.recordedAt), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    "${String.format("%.1f", record.displayWeight)} ${record.unit.label}",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
