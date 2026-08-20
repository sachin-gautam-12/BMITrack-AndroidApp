package com.ivinnovations.bmitrack.presentation.splash

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ivinnovations.bmitrack.BmiTrackApplication
import com.ivinnovations.bmitrack.presentation.auth.AppLogo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/**
 * Checks authentication persistence on startup: if a Firebase session already
 * exists, skip Login entirely and route straight to Onboarding or Dashboard
 * depending on whether the account already has profiles.
 */
@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToDashboard: () -> Unit
) {
    val context = LocalContext.current
    val container = (context.applicationContext as BmiTrackApplication).container

    LaunchedEffect(Unit) {
        delay(600) // brief, intentional splash — not artificially long
        val user = container.authRepository.currentUser
        if (user == null) {
            onNavigateToLogin()
        } else {
            container.profileRepository.syncFromCloud(user.uid)
            val profiles = container.profileRepository.observeProfiles(user.uid).first()
            if (profiles.isEmpty()) onNavigateToOnboarding() else onNavigateToDashboard()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppLogo()
            Spacer(Modifier.height(8.dp))
            Text(
                "Track smarter. Live healthier.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Normal
            )
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator()
        }
    }
}
