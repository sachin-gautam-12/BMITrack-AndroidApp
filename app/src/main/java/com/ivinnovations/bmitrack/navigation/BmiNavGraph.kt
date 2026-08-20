package com.ivinnovations.bmitrack.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ivinnovations.bmitrack.presentation.auth.ForgotPasswordScreen
import com.ivinnovations.bmitrack.presentation.auth.LoginScreen
import com.ivinnovations.bmitrack.presentation.auth.RegisterScreen
import com.ivinnovations.bmitrack.presentation.home.DashboardScreen
import com.ivinnovations.bmitrack.presentation.history.HistoryScreen
import com.ivinnovations.bmitrack.presentation.onboarding.OnboardingScreen
import com.ivinnovations.bmitrack.presentation.settings.SettingsScreen
import com.ivinnovations.bmitrack.presentation.splash.SplashScreen
import com.ivinnovations.bmitrack.presentation.users.AddEditProfileScreen
import com.ivinnovations.bmitrack.presentation.users.ProfilesScreen

@Composable
fun BmiNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) { popUpTo(Screen.Splash.route) { inclusive = true } }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) { popUpTo(Screen.Splash.route) { inclusive = true } }
                },
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Splash.route) { inclusive = true } }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { hasProfiles ->
                    val destination = if (hasProfiles) Screen.Dashboard.route else Screen.Onboarding.route
                    navController.navigate(destination) { popUpTo(Screen.Login.route) { inclusive = true } }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Onboarding.route) { popUpTo(Screen.Login.route) { inclusive = true } }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onDone = {
                    navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Onboarding.route) { inclusive = true } }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToProfiles = { navController.navigate(Screen.Profiles.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToAddUser = { navController.navigate(Screen.AddEditProfile.createRoute()) }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Profiles.route) {
            ProfilesScreen(
                onNavigateBack = { navController.popBackStack() },
                onAddProfile = { navController.navigate(Screen.AddEditProfile.createRoute()) },
                onEditProfile = { id -> navController.navigate(Screen.AddEditProfile.createRoute(id)) },
                onProfileSelected = {
                    navController.navigate(Screen.Dashboard.route) { popUpTo(Screen.Dashboard.route) { inclusive = true } }
                }
            )
        }

        composable(
            route = Screen.AddEditProfile.route,
            arguments = listOf(navArgument("profileId") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val profileId = backStackEntry.arguments?.getString("profileId")?.ifBlank { null }
            AddEditProfileScreen(
                profileId = profileId,
                onDone = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onLoggedOut = {
                    navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                }
            )
        }
    }
}
