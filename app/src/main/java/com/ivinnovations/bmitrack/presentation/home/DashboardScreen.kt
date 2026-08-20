package com.ivinnovations.bmitrack.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ivinnovations.bmitrack.BmiTrackApplication
import com.ivinnovations.bmitrack.domain.model.HeightUnit
import com.ivinnovations.bmitrack.domain.model.WeightUnit
import com.ivinnovations.bmitrack.presentation.components.*
import com.ivinnovations.bmitrack.utils.GenericViewModelFactory

@Composable
fun DashboardScreen(
    onNavigateToHistory: () -> Unit,
    onNavigateToProfiles: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAddUser: () -> Unit
) {
    val context = LocalContext.current
    val container = (context.applicationContext as BmiTrackApplication).container
    val viewModel: DashboardViewModel = viewModel(
        factory = GenericViewModelFactory {
            DashboardViewModel(container.authRepository, container.profileRepository, container.weightRepository)
        }
    )
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = { DashboardBottomBar(onProfiles = onNavigateToProfiles, onSettings = onNavigateToSettings) }
    ) { padding ->
        when {
            state.isLoading -> FullScreenLoading(modifier = Modifier.padding(padding))
            state.activeProfile == null -> EmptyState(
                title = "Create your first profile to start tracking BMI.",
                message = "Add a profile with your weight, height, and gender to get started.",
                actionLabel = "Add Profile",
                onAction = onNavigateToAddUser,
                modifier = Modifier.padding(padding).fillMaxSize().wrapContentSize(Alignment.Center)
            )
            else -> {
                val profile = state.activeProfile!!
                val weightUnitLabel = profile.preferredWeightUnit.label
                val heightUnitLabel = profile.preferredHeightUnit.label
                val displayWeight = if (profile.preferredWeightUnit == WeightUnit.KG) profile.weightKg
                    else profile.weightKg / 0.45359237
                val displayHeight = if (profile.preferredHeightUnit == HeightUnit.CM) profile.heightCm
                    else profile.heightCm / 2.54

                Column(
                    modifier = Modifier
                        .padding(padding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Text(
                        "Good day, ${profile.name} \uD83D\uDC4B",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))

                    BmiScoreCard(bmi = profile.bmi, category = profile.bmiCategory)
                    Spacer(Modifier.height(16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        SummaryCard(
                            title = "Current Weight",
                            value = "${String.format("%.1f", displayWeight)} $weightUnitLabel",
                            icon = Icons.Filled.MonitorWeight,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            title = "Height",
                            value = "${String.format("%.1f", displayHeight)} $heightUnitLabel",
                            icon = Icons.Filled.Height,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(16.dp))

                    WeightHistoryChart(records = state.recentHistory, unitLabel = weightUnitLabel)
                    Spacer(Modifier.height(20.dp))

                    Text("Quick Actions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionChip("History", Icons.Filled.ShowChart, onNavigateToHistory, Modifier.weight(1f))
                        QuickActionChip("Profiles", Icons.Filled.Group, onNavigateToProfiles, Modifier.weight(1f))
                        QuickActionChip("Add User", Icons.Filled.PersonAdd, onNavigateToAddUser, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun QuickActionChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier, onClick = onClick, shape = RoundedCornerShape(14.dp)) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun DashboardBottomBar(onProfiles: () -> Unit, onSettings: () -> Unit) {
    NavigationBar {
        NavigationBarItem(
            selected = true, onClick = { }, icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = false, onClick = onProfiles, icon = { Icon(Icons.Filled.Group, contentDescription = "Profiles") },
            label = { Text("Profiles") }
        )
        NavigationBarItem(
            selected = false, onClick = onSettings, icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}
